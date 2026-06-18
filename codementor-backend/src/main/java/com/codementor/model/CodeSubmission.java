package com.codementor.model;

import lombok.*;
import org.springframework.data.annotation.*;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

// ════════════════════════════════════════════════════════════════
//  CodeSubmission  — main record for every code run
// ════════════════════════════════════════════════════════════════
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@Document(collection = "code_submissions")
 public class CodeSubmission {

    @Id
    private String id;

    private String userId;           // null when auth is not enabled
    private String language;
    private String code;
    private String output;           // stdout
    private String errorOutput;      // stderr
    private boolean hasError;
    private String executionReportId;
    private String aiAnalysisId;

    @CreatedDate
    private LocalDateTime submittedAt;
}
