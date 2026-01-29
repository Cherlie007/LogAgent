package com.logprocessor.logprocessor.tools;

import org.kohsuke.github.*;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class GitHubAutomationTools {

    private final GitHub github;
    private final String repoName;

    public GitHubAutomationTools(GitHub github, @Value("${github.repo}") String repoName) {
        this.github = github;
        this.repoName = repoName;
    }

    @Tool(description = "Fetches code content from GitHub to analyze why a log error occurred")
    public String fetchFileCode(String filePath) throws IOException {
        return github.getRepository(repoName)
                .getFileContent(filePath)
                .getContent();
    }

    @Tool(description = "Submits a Pull Request with code changes to fix a reported bug")
    public String submitFixPR(String filePath, String fixedCode, String explanation) throws IOException {
        GHRepository repo = github.getRepository(repoName);
        String branchName = "ai-auto-fix-" + System.currentTimeMillis();

        // Create branch from 'main'
        String masterSha = repo.getRef("heads/main").getObject().getSha();
        repo.createRef("refs/heads/" + branchName, masterSha);

        // Update file
        repo.getFileContent(filePath).update(fixedCode, "AI Fix: " + explanation, branchName);

        // Create PR
        GHPullRequest pr = repo.createPullRequest("AI Suggested Fix", branchName, "main", explanation);
        return "PR Created: " + pr.getHtmlUrl();
    }
}