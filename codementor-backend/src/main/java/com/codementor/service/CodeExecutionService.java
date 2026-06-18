package com.codementor.service;

import com.codementor.docker.DockerExecutorService;
import com.codementor.docker.ExecutionResult;
import com.codementor.dto.CodeRequestDTO;
import com.codementor.dto.CodeResponseDTO;
import com.codementor.model.CodeSubmission;
import com.codementor.model.ExecutionReport;
import com.codementor.repository.CodeSubmissionRepository;
import com.codementor.repository.ExecutionReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Orchestrates the full execution flow:
 * validate → execute in Docker → persist → return response
 */

@Slf4j

@Service
@RequiredArgsConstructor
public class CodeExecutionService {

    private final DockerExecutorService dockerExecutor;
    private final CodeSubmissionRepository submissionRepo;
    private final ExecutionReportRepository reportRepo;
    private final CodeWrapperService wrapperService;


    public CodeResponseDTO execute(CodeRequestDTO request) {
        log.info("Executing {} code ({} chars)", request.getLanguage(), request.getCode().length());

        // Wrap code if needed
        String wrappedCode =
                wrapperService.wrap(
                        request.getCode(),
                        request.getLanguage()
                );

        // 1. Run in Docker
        ExecutionResult result = dockerExecutor.execute(wrappedCode, request.getLanguage());

        // 2. Persist submission
        CodeSubmission submission = CodeSubmission.builder()
            .language(request.getLanguage())
            .code(request.getCode())
            .output(result.getStdout())
            .errorOutput(result.getStderr())
            .hasError(!result.isSuccess())
            .submittedAt(LocalDateTime.now())
            .build();
        submission = submissionRepo.save(submission);

        // 3. Persist execution report
        ExecutionReport report = ExecutionReport.builder()
            .submissionId(submission.getId())
            .executionTimeMs(result.getExecutionTimeMs())
            .memoryUsageKb(result.getMemoryUsageKb())
            .cpuUsagePercent(result.getCpuUsagePercent())
            .exitCode(result.getExitCode())
            .timedOut(result.isTimedOut())
            .compilationError(result.isCompilationError())
            .createdAt(LocalDateTime.now())
            .build();
        reportRepo.save(report);

        // 4. Update submission with report id
        submission.setExecutionReportId(report.getId());
        submissionRepo.save(submission);

        // 5. Build response DTO
        return CodeResponseDTO.builder()
            .submissionId(submission.getId())
            .language(request.getLanguage())
            .output(result.getStdout())
            .errorOutput(result.getStderr())
            .success(result.isSuccess())
            .compilationError(result.isCompilationError())
            .timedOut(result.isTimedOut())
            .executedAt(submission.getSubmittedAt())
            .stats(com.codementor.dto.ExecutionStatsDTO.builder()
                .executionTimeMs(result.getExecutionTimeMs())
                .memoryUsageKb(result.getMemoryUsageKb())
                .cpuUsagePercent(result.getCpuUsagePercent())
                .exitCode(result.getExitCode())
                .build())
            .build();
    }
}
