package com.codementor.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

// ── Request DTOs ──────────────────────────────────────────────────────────

/** Sent by frontend to execute code */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CodeRequestDTO {

    @NotBlank(message = "Language is required")
    private String language;

    @NotBlank(message = "Code is required")
    @Size(max = 50000, message = "Code too large (max 50KB)")
    private String code;

    private String stdin;   // optional standard input
}
