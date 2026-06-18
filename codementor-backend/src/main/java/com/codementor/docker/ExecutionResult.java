package com.codementor.docker;

import lombok.Builder;
import lombok.Getter;

/**
 * Immutable result object returned by DockerExecutorService
 * after a container finishes executing user code.
 */
@Getter
@Builder
public class ExecutionResult {

    /** Standard output from the program */
    private final String stdout;

    /** Standard error (compile errors, runtime exceptions, stderr) */
    private final String stderr;

    /** Process exit code — 0 = success */
    private final int exitCode;

    /** Wall-clock execution time in milliseconds */
    private final long executionTimeMs;

    /** Peak memory usage in kilobytes (from Docker stats) */
    private final long memoryUsageKb;

    /** CPU usage percentage snapshot */
    private final double cpuUsagePercent;

    /** Whether the execution was cut short by the timeout */
    private final boolean timedOut;

    /** Whether compilation failed (for compiled languages) */
    private final boolean compilationError;

    // ── Convenience helpers ──────────────────────────────────────────────

    public boolean isSuccess() {
        return exitCode == 0 && !timedOut && !compilationError;
    }

    public String getCombinedOutput() {
        StringBuilder sb = new StringBuilder();
        if (stdout != null && !stdout.isBlank()) sb.append(stdout);
        if (stderr != null && !stderr.isBlank()) {
            if (!sb.isEmpty()) sb.append("\n");
            sb.append(stderr);
        }
        return sb.toString();
    }

    public static ExecutionResult timeout() {
        return ExecutionResult.builder()
            .stdout("")
            .stderr("Execution timed out. Your code exceeded the time limit.")
            .exitCode(124)
            .timedOut(true)
            .compilationError(false)
            .executionTimeMs(0)
            .memoryUsageKb(0)
            .cpuUsagePercent(0)
            .build();
    }

    public static ExecutionResult compilationFailure(String errorOutput) {
        return ExecutionResult.builder()
            .stdout("")
            .stderr(errorOutput)
            .exitCode(1)
            .timedOut(false)
            .compilationError(true)
            .executionTimeMs(0)
            .memoryUsageKb(0)
            .cpuUsagePercent(0)
            .build();
    }
}
