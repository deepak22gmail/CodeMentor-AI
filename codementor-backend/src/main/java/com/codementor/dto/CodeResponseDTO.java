package com.codementor.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

/** Full response after code execution */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CodeResponseDTO {
    private String submissionId;
    private String language;
    private String output;
    private String errorOutput;
    private boolean success;
    private boolean compilationError;
    private boolean timedOut;
    private ExecutionStatsDTO stats;
    private LocalDateTime executedAt;
}

/** Execution analytics */
//@Data @NoArgsConstructor @AllArgsConstructor @Builder
//class ExecutionStatsDTO {
//    private long executionTimeMs;
//    private long memoryUsageKb;
//    private double cpuUsagePercent;
//    private int exitCode;
//}

/** AI analysis result */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
class AIAnalysisDTO {
    private String submissionId;
    private String timeComplexity;
    private String spaceComplexity;
    private int qualityScore;
    private List<String> optimizationSuggestions;
    private List<String> bestPractices;
}

/** Security scan result */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
class SecurityReportDTO {
    private String submissionId;
    private List<String> securityIssues;
    private String severity;      // LOW / MEDIUM / HIGH / CRITICAL
    private boolean safe;
}

/** Code explanation result */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
class ExplanationDTO {
    private String submissionId;
    private String lineByLineExplanation;
    private String algorithmSummary;
    private String beginnerExplanation;
}

/** Debug assistance result */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
class DebugDTO {
    private String submissionId;
    private String errorExplanation;
    private String probableCause;
    private List<String> fixSuggestions;
}

/** Optimized code + comparison */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
class OptimizeDTO {
    private String submissionId;
    private String originalCode;
    private String optimizedCode;
    private int originalScore;
    private int optimizedScore;
}

/** History list item */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
class HistoryItemDTO {
    private String id;
    private String language;
    private String codePreview;   // first 200 chars
    private boolean success;
    private java.time.LocalDateTime submittedAt;
    private int qualityScore;     // from ai_analysis if present
}
