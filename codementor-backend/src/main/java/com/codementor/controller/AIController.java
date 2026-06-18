package com.codementor.controller;

import com.codementor.dto.CodeRequestDTO;
import com.codementor.dto.CodeResponseDTO;
import com.codementor.model.AIAnalysis;
import com.codementor.service.AIAnalysisService;
import com.codementor.service.CodeExecutionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIAnalysisService aiService;
    private final CodeExecutionService codeExecutionService;

    @PostMapping("/analyze")
    public ResponseEntity<?> analyze(
            @RequestBody Map<String, String> body) {

        try {

            String code = body.get("code");
            String language = body.get("language");
            String submissionId =
                    body.getOrDefault("submissionId", "temp");

            System.out.println("===== ANALYZE HIT =====");
            System.out.println("Language: " + language);

            CodeRequestDTO request = new CodeRequestDTO();
            request.setCode(code);
            request.setLanguage(language);

            CodeResponseDTO execution =
                    codeExecutionService.execute(request);

            // Compilation Error
            if (execution.isCompilationError()) {

                return ResponseEntity.badRequest().body(
                        Map.of(
                                "success", false,
                                "type", "COMPILATION_ERROR",
                                "message", execution.getErrorOutput()
                        )
                );
            }

            // Runtime Error
            if (!execution.isSuccess()) {

                return ResponseEntity.badRequest().body(
                        Map.of(
                                "success", false,
                                "type", "RUNTIME_ERROR",
                                "message", execution.getErrorOutput()
                        )
                );
            }

            AIAnalysis result =
                    aiService.analyzeCode(
                            submissionId,
                            code,
                            language
                    );

            return ResponseEntity.ok(result);

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity.internalServerError().body(
                    Map.of(
                            "success", false,
                            "message", e.getMessage()
                    )
            );
        }
    }

    @PostMapping("/security-scan")
    public ResponseEntity<?> securityScan(
            @RequestBody Map<String, String> body) {

        return ResponseEntity.ok(
                aiService.securityScan(
                        body.get("submissionId"),
                        body.get("code"),
                        body.get("language")
                )
        );
    }

    @PostMapping("/explain")
    public ResponseEntity<?> explain(
            @RequestBody Map<String, String> body) {

        return ResponseEntity.ok(
                aiService.explainCode(
                        body.get("submissionId"),
                        body.get("code"),
                        body.get("language")
                )
        );
    }

    @PostMapping("/debug")
    public ResponseEntity<?> debug(
            @RequestBody Map<String, String> body) {

        return ResponseEntity.ok(
                aiService.debugCode(
                        body.get("submissionId"),
                        body.get("code"),
                        body.get("language"),
                        body.get("errorOutput")
                )
        );
    }

    @PostMapping("/optimize")
    public ResponseEntity<?> optimize(
            @RequestBody Map<String, String> body) {

        return ResponseEntity.ok(
                aiService.optimizeCode(
                        body.get("submissionId"),
                        body.get("code"),
                        body.get("language")
                )
        );
    }
}