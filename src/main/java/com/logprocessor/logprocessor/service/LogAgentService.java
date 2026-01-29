package com.logprocessor.logprocessor.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import com.logprocessor.logprocessor.tools.GitHubAutomationTools;

@Service
public class LogAgentService {

    private final ChatClient chatClient;

    public LogAgentService(ChatClient.Builder builder, GitHubAutomationTools gitHubTools) {
        this.chatClient = builder
                .defaultTools(gitHubTools) // Connect the GitHub tools here
                .defaultSystem("""
                        You are a Senior Software Engineer.
                        When you receive a JSON log error:
                        1. Identify the file path and line number from the stack trace.
                        2. Use 'fetchFileCode' to read that code.
                        3. Determine the fix.
                        4. Use 'submitFixPR' to submit the fix.
                        If you unable to use a tool(fetchFileCode or submitFixPR) or if the tool is not working as expected, then tell me in details what is the issue with the tool
                        If you do not find the file path or line number, Suggest the solution in the form of a comment.
                        """)
                .build();
    }

    public String handleLogAndFix(String jsonLog) {
        return chatClient.prompt()
                .user("Analyze and fix this log: " + jsonLog)
                .call()
                .content();
    }
}
