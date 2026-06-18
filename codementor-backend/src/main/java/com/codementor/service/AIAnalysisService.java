package com.codementor.service;

import com.codementor.model.AIAnalysis;
import com.codementor.repository.AIAnalysisRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIAnalysisService {

    private final GroqAIService groq;
    private final AIAnalysisRepository analysisRepo;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // ───────────────── ANALYZE ─────────────────

    public AIAnalysis analyzeCode(String submissionId, String code, String language) {

        System.out.println("===== AI ANALYSIS START =====");
        System.out.println("Language = " + language);

        String json = groq.analyzeCode(code, language);

        System.out.println("GROQ RESPONSE:");
        System.out.println(json);

        try {

            JsonNode node = objectMapper.readTree(json);

            AIAnalysis analysis = AIAnalysis.builder()
                    .submissionId(submissionId)
                    .timeComplexity(node.path("timeComplexity").asText())
                    .spaceComplexity(node.path("spaceComplexity").asText())
                    .qualityScore(node.path("qualityScore").asInt())
                    .optimizationSuggestions(
                            toList(node.path("optimizationSuggestions")))
                    .bestPractices(
                            toList(node.path("bestPractices")))
                    .analysisType("FULL")
                    .aiModel("llama-3.3-70b-versatile")
                    .build();

            return analysisRepo.save(analysis);

        } catch (Exception e) {

            log.error("Failed to parse AI analysis response", e);

            throw new RuntimeException(
                    "AI response parsing failed", e);
        }
    }

    // ───────────────── SECURITY ─────────────────

    public AIAnalysis securityScan(
            String submissionId,
            String code,
            String language) {

        String json = groq.securityScan(code, language);

        try {

            JsonNode node = objectMapper.readTree(json);

            AIAnalysis analysis = AIAnalysis.builder()
                    .submissionId(submissionId)
                    .securityIssues(
                            toList(node.path("securityIssues")))
                    .securitySeverity(
                            node.path("severity").asText("LOW"))
                    .analysisType("SECURITY")
                    .aiModel("llama-3.3-70b-versatile")
                    .build();

            return analysisRepo.save(analysis);

        } catch (Exception e) {

            log.error("Failed to parse security scan response", e);

            throw new RuntimeException(
                    "Security scan parsing failed", e);
        }
    }

    // ───────────────── EXPLAIN ─────────────────

    public AIAnalysis explainCode(
            String submissionId,
            String code,
            String language) {

        String json = groq.explainCode(code, language);

        try {

            JsonNode node = objectMapper.readTree(json);

            AIAnalysis analysis = AIAnalysis.builder()
                    .submissionId(submissionId)
                    .lineByLineExplanation(
                            node.path("lineByLineExplanation").asText())
                    .algorithmSummary(
                            node.path("algorithmSummary").asText())
                    .beginnerExplanation(
                            node.path("beginnerExplanation").asText())
                    .analysisType("EXPLAIN")
                    .aiModel("llama-3.3-70b-versatile")
                    .build();

            return analysisRepo.save(analysis);

        } catch (Exception e) {

            log.error("Failed to parse explanation response", e);

            throw new RuntimeException(
                    "Explanation parsing failed", e);
        }
    }

    // ───────────────── DEBUG ─────────────────

    public AIAnalysis debugCode(
            String submissionId,
            String code,
            String language,
            String errorOutput) {

        String json =
                groq.debugCode(code, language, errorOutput);

        try {

            JsonNode node = objectMapper.readTree(json);

            AIAnalysis analysis = AIAnalysis.builder()
                    .submissionId(submissionId)
                    .errorExplanation(
                            node.path("errorExplanation").asText())
                    .probableCause(
                            node.path("probableCause").asText())
                    .fixSuggestions(
                            toList(node.path("fixSuggestions")))
                    .analysisType("DEBUG")
                    .aiModel("llama-3.3-70b-versatile")
                    .build();

            return analysisRepo.save(analysis);

        } catch (Exception e) {

            log.error("Failed to parse debug response", e);

            throw new RuntimeException(
                    "Debug parsing failed", e);
        }
    }

    // ───────────────── OPTIMIZE ─────────────────

    public AIAnalysis optimizeCode(
            String submissionId,
            String code,
            String language) {

        String json = groq.optimizeCode(code, language);

        try {

            JsonNode node = objectMapper.readTree(json);

            AIAnalysis analysis = AIAnalysis.builder()
                    .submissionId(submissionId)
                    .optimizedCode(
                            node.path("optimizedCode").asText())
                    .qualityScore(
                            node.path("originalScore").asInt())
                    .optimizedCodeScore(
                            node.path("optimizedScore").asInt())
                    .optimizationSuggestions(
                            toList(node.path("improvements")))
                    .analysisType("OPTIMIZE")
                    .aiModel("llama-3.3-70b-versatile")
                    .build();

            return analysisRepo.save(analysis);

        } catch (Exception e) {

            log.error("Failed to parse optimize response", e);

            throw new RuntimeException(
                    "Optimize parsing failed", e);
        }
    }

    // ───────────────── UTILITY ─────────────────

    private List<String> toList(JsonNode arrayNode) {

        List<String> result = new ArrayList<>();

        if (arrayNode.isArray()) {
            arrayNode.forEach(
                    n -> result.add(n.asText()));
        }

        return result;
    }
}