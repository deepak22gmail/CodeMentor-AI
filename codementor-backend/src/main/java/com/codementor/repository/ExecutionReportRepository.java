package com.codementor.repository;

import com.codementor.model.ExecutionReport;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ExecutionReportRepository
        extends MongoRepository<ExecutionReport, String> {

    Optional<ExecutionReport> findBySubmissionId(String submissionId);
}