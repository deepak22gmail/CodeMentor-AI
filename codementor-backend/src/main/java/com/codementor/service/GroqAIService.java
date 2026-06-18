package com.codementor.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Slf4j
@Service
public class GroqAIService {

    @Value("${app.ai.groq.api-key}")
    private String apiKey;

    @Value("${app.ai.groq.model}")
    private String model;

    @Value("${app.ai.groq.base-url}")
    private String baseUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public String analyzeCode(String code, String language) {
        String prompt = """
        Analyze this %s code and return ONLY JSON:
        {
          "timeComplexity":"",
          "spaceComplexity":"",
          "qualityScore":75,
          "optimizationSuggestions":[""],
          "bestPractices":[""]
        }

        Code:
        %s
        """.formatted(language, code);

        return callGroq(prompt);
    }

    public String securityScan(String code, String language) {
        String prompt = """
        Security scan this %s code and return ONLY JSON:
        {
          "securityIssues":[""],
          "severity":"LOW",
          "safe":true,
          "details":""
        }

        Code:
        %s
        """.formatted(language, code);

        return callGroq(prompt);
    }

    public String explainCode(String code, String language) {
        String prompt = """
        Explain this %s code and return ONLY JSON:
        {
          "lineByLineExplanation":"",
          "algorithmSummary":"",
          "beginnerExplanation":""
        }

        Code:
        %s
        """.formatted(language, code);

        return callGroq(prompt);
    }

    public String debugCode(String code, String language, String errorOutput) {
        String prompt = """
        Debug this %s code and return ONLY JSON:
        {
          "errorExplanation":"",
          "probableCause":"",
          "fixSuggestions":[""]
        }

        Error:
        %s

        Code:
        %s
        """.formatted(language, errorOutput, code);

        return callGroq(prompt);
    }

    public String optimizeCode(String code, String language) {
        String prompt = """
        Optimize this %s code and return ONLY JSON:
        {
          "optimizedCode":"",
          "originalScore":60,
          "optimizedScore":90,
          "improvements":[""]
        }

        Code:
        %s
        """.formatted(language, code);

        return callGroq(prompt);
    }

    private String callGroq(String prompt) {

        try {

            String requestBody = """
            {
              "model":"%s",
              "messages":[
                {
                  "role":"user",
                  "content":%s
                }
              ],
              "temperature":0.3
            }
            """.formatted(
                    model,
                    objectMapper.writeValueAsString(prompt)
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .timeout(Duration.ofSeconds(30))
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request,
                            HttpResponse.BodyHandlers.ofString());

            log.info("Groq Response: {}", response.body());

            JsonNode root =
                    objectMapper.readTree(response.body());

            return root
                    .path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText()
                    .replaceAll("```json", "")
                    .replaceAll("```", "")
                    .trim();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Groq API Error: " + e.getMessage(), e);
        }
    }
}