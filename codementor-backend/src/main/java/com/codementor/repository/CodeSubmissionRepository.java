package com.codementor.repository;

import com.codementor.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CodeSubmissionRepository extends MongoRepository<com.codementor.model.CodeSubmission, String> {
    Page<com.codementor.model.CodeSubmission> findAllByOrderBySubmittedAtDesc(Pageable pageable);
    List<com.codementor.model.CodeSubmission> findByLanguageOrderBySubmittedAtDesc(String language);
    Optional<com.codementor.model.CodeSubmission> findById(String id);
}
