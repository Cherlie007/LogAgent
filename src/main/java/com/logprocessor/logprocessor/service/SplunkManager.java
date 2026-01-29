package com.logprocessor.logprocessor.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.splunk.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import javax.net.ssl.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import java.io.InputStream;
import java.security.cert.X509Certificate;
import java.util.*;

@Service
public class SplunkManager {

    @Value("${splunk.service.host}")
    private String splunkServiceHost;

    @Value("${splunk.service.port}")
    private int splunkServicePort;

    @Value("${splunk.service.username}")
    private String splunkServiceUsername;

    @Value("${splunk.service.password}")
    private String splunkServicePassword;

    @Autowired
    private LogAgentService logAgentService;

    private static final Logger log = LoggerFactory.getLogger(SplunkManager.class);

    static {
        try {
            TrustManager[] trustAllCerts = new TrustManager[] {
                    new X509TrustManager() {
                        public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                            return null;
                        }

                        public void checkClientTrusted(X509Certificate[] certs, String authType) {
                        }

                        public void checkServerTrusted(X509Certificate[] certs, String authType) {
                        }
                    }
            };

            SSLContext sc = SSLContext.getInstance("SSL");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

            HostnameVerifier allHostsValid = (hostname, session) -> true;
            HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);

            com.splunk.Service.setValidateCertificates(false);
        } catch (Exception e) {
            log.error("Failed to initialize SSL bypass", e);
        }
    }

    private com.splunk.Service getSplunkService() {
        HttpService.setSslSecurityProtocol(SSLSecurityProtocol.TLSv1_2);
        com.splunk.Service.setValidateCertificates(false);

        ServiceArgs args = new ServiceArgs();
        args.setHost(splunkServiceHost);
        args.setPort(splunkServicePort);
        args.setUsername(splunkServiceUsername);
        args.setPassword(splunkServicePassword);
        return com.splunk.Service.connect(args);
    }

    // WRITE: Uses MDC so sessionId becomes a searchable JSON field
    public String writeLog(String sessionId, String message) {
        try {
            MDC.put("sessionId", sessionId);
            log.info(message);
            if(message.contains("error") || message.contains("Error")) {
                ObjectMapper objectMapper = new ObjectMapper();
                String errorDetails = objectMapper.writeValueAsString(readLogsBySession(sessionId));
                return logAgentService.handleLogAndFix(errorDetails);
            }
            return "Log written successfully";
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to write log";
        } finally {
            MDC.clear();
        }
    }

    // READ: Queries Splunk and returns a list of matching events
    public List<Map<String, String>> readLogsBySession(String sessionId) throws Exception {
        com.splunk.Service service = getSplunkService();
        String query = "search index=\"main\" sourcetype=\"dynamic-ui-logger-logs\" | spath \"properties.sessionId\" | search \"properties.sessionId\"=\""
                + sessionId + "\"";

        Args oneshotArgs = new Args();
        oneshotArgs.put("output_mode", "json");

        InputStream resultsStream = service.oneshotSearch(query, oneshotArgs);

        // ResultsReaderJson parses the raw stream into a readable Map
        ResultsReaderJson reader = new ResultsReaderJson(resultsStream);
        List<Map<String, String>> results = new ArrayList<>();

        Event event;
        while ((event = reader.getNextEvent()) != null) {
            Map<String, String> eventMap = new HashMap<>();
            for (String key : event.keySet()) {
                eventMap.put(key, event.get(key));
            }
            results.add(eventMap);
        }
        return results;
    }
}