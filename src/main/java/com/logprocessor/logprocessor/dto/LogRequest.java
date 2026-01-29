package com.logprocessor.logprocessor.dto;

import java.util.Map;

public class LogRequest {
    private Map<String, Object> header;
    private String logs;
    private Long timestamp;

    public LogRequest() {
    }

    public LogRequest(Map<String, Object> header, String logs, Long timestamp) {
        this.header = header;
        this.logs = logs;
        this.timestamp = timestamp;
    }

    public Map<String, Object> getHeader() {
        return header;
    }

    public void setHeader(Map<String, Object> header) {
        this.header = header;
    }

    public String getLogs() {
        return logs;
    }

    public void setLogs(String logs) {
        this.logs = logs;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "LogRequest{" +
                "header=" + header +
                ", logs='" + logs + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
