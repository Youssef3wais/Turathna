package com.turathna.publishing.service;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.turathna.publishing.dto.submission.SubmissionResponse;
import com.turathna.publishing.exception.BadRequestException;
import com.turathna.publishing.exception.InvalidSubmissionStateException;
import com.turathna.publishing.exception.ResourceNotFoundException;
import com.turathna.publishing.mapper.SubmissionMapper;
import com.turathna.publishing.model.PostSubmission;
import com.turathna.publishing.model.SubmissionStatus;
import com.turathna.publishing.repository.SubmissionRepository;

@Service
public class ModerationService {

    private static final int MAX_PAGE_SIZE = 100;

    private final SubmissionRepository submissionRepository;
    private final SubmissionMapper submissionMapper;
    private final OutboxEventService outboxEventService;

    public ModerationService(
            SubmissionRepository submissionRepository,
            SubmissionMapper submissionMapper,
            OutboxEventService outboxEventService) {
        this.submissionRepository = submissionRepository;
        this.submissionMapper = submissionMapper;
        this.outboxEventService = outboxEventService;
    }

    @Transactional(readOnly = true)
    public Page<SubmissionResponse> getPendingSubmissions(int page, int size) {
        Pageable pageable = pageable(page, size);
        return submissionRepository.findByStatusOrderBySubmittedAtAsc(
                        SubmissionStatus.PENDING, pageable)
                .map(submissionMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public SubmissionResponse getSubmission(Integer id) {
        return submissionMapper.toResponse(findSubmission(id));
    }

    @Transactional
    public SubmissionResponse approve(
            Integer id, Integer reviewerId, String reviewNote) {
        PostSubmission submission = requirePending(id, reviewerId);
        submission.setStatus(SubmissionStatus.APPROVED);
        submission.setReviewedAt(LocalDateTime.now());
        submission.setReviewerId(reviewerId);
        submission.setReviewNote(reviewNote);

        PostSubmission saved = submissionRepository.save(submission);
        outboxEventService.enqueueApprovedEvent(saved);
        return submissionMapper.toResponse(saved);
    }

    @Transactional
    public SubmissionResponse reject(
            Integer id, Integer reviewerId, String reviewNote) {
        PostSubmission submission = requirePending(id, reviewerId);
        submission.setStatus(SubmissionStatus.REJECTED);
        submission.setReviewedAt(LocalDateTime.now());
        submission.setReviewerId(reviewerId);
        submission.setReviewNote(reviewNote);
        return submissionMapper.toResponse(submissionRepository.save(submission));
    }

    private PostSubmission requirePending(Integer id, Integer reviewerId) {
        if (reviewerId == null || reviewerId < 1) {
            throw new BadRequestException("Reviewer ID must be positive");
        }
        PostSubmission submission = findSubmission(id);
        if (submission.getStatus() != SubmissionStatus.PENDING) {
            throw new InvalidSubmissionStateException(
                    "Only pending submissions can be reviewed");
        }
        return submission;
    }

    private PostSubmission findSubmission(Integer id) {
        if (id == null || id < 1) {
            throw new BadRequestException("Submission ID must be positive");
        }
        return submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Submission with ID " + id + " was not found"));
    }

    private Pageable pageable(int page, int size) {
        if (page < 0) {
            throw new BadRequestException("Page must not be negative");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException(
                    "Page size must be between 1 and " + MAX_PAGE_SIZE);
        }
        return PageRequest.of(
                page, size, Sort.by(Sort.Direction.ASC, "submittedAt"));
    }
}
