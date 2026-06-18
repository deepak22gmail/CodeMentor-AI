package com.codementor.repository;

import com.codementor.model.AIAnalysis;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AIAnalysisRepository
        extends MongoRepository<AIAnalysis, String> {

    Optional<AIAnalysis> findBySubmissionId(String submissionId);
}