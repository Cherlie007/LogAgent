# 🚀 LogAgent: The Autonomous Log Remediation Engine

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-1.0.0--M6-blue.svg)](https://spring.io/projects/spring-ai)

**LogAgent** is a state-of-the-art autonomous system designed to bridge the gap between observability and remediation. Built with **Spring Boot** and **Spring AI**, it doesn't just monitor logs—it understands them, fetches the problematic code, and submits fixes via Pull Requests automatically.

![Architecture Diagram](assets/architecture_diagram.png)

---

## 🏗 Architecture

The system follows a reactive flow from error detection to autonomous resolution:

```mermaid
graph TD
    A[Application Logs] -->|POST /logs/send| B(Splunk HEC)
    B -->|Index & Search| C{SplunkManager}
    C -->|Identify Error| D[LogAgentService]
    D -->|Reasoning| E[Spring AI / OpenAI]
    E -->|Tool Call: fetchFileCode| F[GitHub API]
    F -->|Return Code| E
    E -->|Analyze & Suggest Fix| D
    D -->|Tool Call: submitFixPR| G[GitHub API]
    G -->|Create PR| H[Repository Main branch]
    H -->|Human Review| I[Resolved ✅]
```

---

## ✨ Key Features

-   **🔍 Real-time Splunk Integration**: Ingests logs via Splunk HEC and queries the Splunk indexing layer for deep contextual analysis.
-   **🤖 AI-Powered Reasoning**: Leverages cutting-edge LLMs (DeepSeek, Codestral) to perform root-cause analysis on stack traces.
-   **🛠 Autonomous Tooling**:
    -   `fetchFileCode`: Reads source code directly from GitHub where the error occurred.
    -   `submitFixPR`: Generates a bug fix, creates a new branch, and opens a PR for review.
-   **🛡️ SSL Bypass & Resilience**: Built-in handling for self-signed certificates in Splunk environments.
-   **🧩 JSON-First Observability**: Uses Logstash encoders and MDC to ensure all logs are searchable and structured.

---

## 🤖 AI Technologies & Keywords

This project is built using modern AI patterns:
-   **Spring AI**: Framework for integrating AI models into enterprise Java apps.
-   **Function Calling / Tool Calling**: Enabling the LLM to interact with external systems (GitHub).
-   **Prompt Engineering**: Specialized system prompts for "Senior Software Engineer" reasoning.
-   **LLM Orchestration**: Using `ChatClient` with default tools for seamless agentic behavior.
-   **Models**: Optimized for **Codestral** and **DeepSeek-V3**.

---

## 🚀 Usage Guide

### 1. Prerequisites
-   Java 17+
-   Maven 3.x
-   Splunk Instance (HEC and Management port 8089 enabled)
-   GitHub Personal Access Token (PAT)

### 2. Configuration
Update `src/main/resources/application.properties` with your credentials:

```properties
# Splunk
splunk.hec.url=https://your-splunk-host:8088
splunk.service.host=your-splunk-host

# AI
spring.ai.openai.api-key=your-hf-or-openai-key
spring.ai.openai.base-url=https://router.huggingface.co

# GitHub
github.token=your-pat-token
github.repo=username/repository
```

### 3. Run the Application
```bash
mvn spring-boot:run
```

### 4. Inject a Log
Send a JSON payload to trigger the AI agent:
```bash
curl -X POST http://localhost:8080/logs/send \
     -H "Content-Type: application/json" \
     -d '{"sid": "session-123", "message": "NullPointerException at com.example.App:45"}'
```

---

## 🤝 Collaboration

I welcome collaboration! This project is an experiment in autonomous DevOps (AI-Ops). 
-   **Fork** the repo.
-   **Create** your feature branch.
-   **Submit** a PR.
Let's build the future of automated debugging together!

---

## 📄 License

This project is licensed under the **MIT License** - see the [LICENSE](LICENSE) file for details.

---
*Built with ❤️ by [Cherlie007](https://github.com/Cherlie007)*
