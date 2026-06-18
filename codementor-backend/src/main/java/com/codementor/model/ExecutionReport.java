package com.codementor.model;

import lombok.*;
import org.springframework.data.annotation.*;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
@Document(collection = "execution_reports")
public class ExecutionReport {

    @Id
    private String id;

    private String submissionId;
    private long executionTimeMs;
    private long memoryUsageKb;
    private double cpuUsagePercent;
    private int exitCode;
    private boolean timedOut;
    private boolean compilationError;

    @CreatedDate
    private LocalDateTime createdAt;
}
