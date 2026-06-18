package com.codementor.model;

import lombok.*;
import org.springframework.data.annotation.*;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
@Document(collection = "ai_analysis")
public class AIAnalysis {

    @Id
    private String id;

    private String submissionId;

    // Complexity Analysis
    private String timeComplexity;
    private String spaceComplexity;
    private int qualityScore;          // 0–100
    private List<String> optimizationSuggestions;
    private List<String> bestPractices;

    // Security Scan
    private List<String> securityIssues;
    private String securitySeverity;   // LOW / MEDIUM / HIGH / CRITICAL

    // Explanation
    private String lineByLineExplanation;
    private String algorithmSummary;
    private String beginnerExplanation;

    // Debug
    private String errorExplanation;
    private String probableCause;
    private List<String> fixSuggestions;

    // Optimized code
    private String optimizedCode;
    private int optimizedCodeScore;

    private String analysisType;       // FULL / SECURITY / EXPLAIN / DEBUG / OPTIMIZE
    private String aiModel;

    @CreatedDate
    private LocalDateTime createdAt;
}
