package com.codementor.service;

import com.codementor.dto.CodeResponseDTO;
import com.codementor.dto.ExecutionStatsDTO;
import com.codementor.model.*;
import com.codementor.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class HistoryService {

    private final CodeSubmissionRepository submissionRepo;
    private final ExecutionReportRepository reportRepo;
    private final AIAnalysisRepository analysisRepo;

    public Page<Map<String, Object>> getHistory(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("submittedAt").descending());
        return submissionRepo.findAllByOrderBySubmittedAtDesc(pageable)
            .map(this::toSummary);
    }

    public Map<String, Object> getById(String id) {
        CodeSubmission submission = submissionRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Submission not found: " + id));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("submission", submission);

        reportRepo.findBySubmissionId(id).ifPresent(r -> result.put("executionReport", r));
        analysisRepo.findBySubmissionId(id).ifPresent(a -> result.put("aiAnalysis", a));

        return result;
    }

    public void deleteById(String id) {
        submissionRepo.deleteById(id);
        log.info("Deleted submission: {}", id);
    }

    private Map<String, Object> toSummary(CodeSubmission s) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", s.getId());
        map.put("language", s.getLanguage());
        map.put("codePreview", s.getCode() != null
            ? s.getCode().substring(0, Math.min(200, s.getCode().length())) : "");
        map.put("success", !s.isHasError());
        map.put("submittedAt", s.getSubmittedAt());
        return map;
    }
}
