package com.turathna.publishing.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.turathna.publishing.model.PostSubmission;
import com.turathna.publishing.model.SubmissionStatus;

public interface SubmissionRepository
        extends JpaRepository<PostSubmission, Integer> {

    Page<PostSubmission> findByAuthorId(Integer authorId, Pageable pageable);

    Page<PostSubmission> findByStatusOrderBySubmittedAtAsc(
            SubmissionStatus status, Pageable pageable);

    Optional<PostSubmission> findByIdAndAuthorId(Integer id, Integer authorId);
}
