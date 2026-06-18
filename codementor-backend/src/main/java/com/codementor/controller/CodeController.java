package com.codementor.controller;

import com.codementor.dto.CodeRequestDTO;
import com.codementor.dto.CodeResponseDTO;
import com.codementor.service.CodeExecutionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/code")
@RequiredArgsConstructor
public class CodeController {

    private final CodeExecutionService executionService;

    /**
     * POST /api/code/execute
     * Executes user code in a Docker container and returns output + stats.
     */
    @PostMapping("/execute")
    public ResponseEntity<CodeResponseDTO> execute(
            @Valid @RequestBody CodeRequestDTO request) {

        log.info("Execute request — language: {}", request.getLanguage());
        CodeResponseDTO response = executionService.execute(request);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/code/languages
     * Returns list of supported languages.
     */
    @GetMapping("/languages")
    public ResponseEntity<?> getSupportedLanguages() {
        return ResponseEntity.ok(java.util.List.of(
            "python", "javascript", "java", "c", "cpp",
            "go", "rust", "kotlin", "php", "csharp"
        ));
    }
}
