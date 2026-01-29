package com.logprocessor.Configuration;

import java.io.IOException;

import org.kohsuke.github.GitHub;
import org.kohsuke.github.GitHubBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GitHubConfig {
    @Bean
    public GitHub gitHubClient(@Value("${github.token}") String token) throws IOException {
        return new GitHubBuilder().withAppInstallationToken(token).build();
    }
}