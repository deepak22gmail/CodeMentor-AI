package com.codementor.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExecutionStatsDTO {
    private long executionTimeMs;
    private long memoryUsageKb;
    private double cpuUsagePercent;
    private int exitCode;
}
