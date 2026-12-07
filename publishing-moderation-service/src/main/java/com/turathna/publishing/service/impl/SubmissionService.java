package com.turathna.publishing.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.turathna.publishing.client.ContentDiscoveryClient;
import com.turathna.publishing.dto.submission.CreateSubmissionDto;
import com.turathna.publishing.dto.submission.SubmissionResponse;
import com.turathna.publishing.exception.BadRequestException;
import com.turathna.publishing.exception.ResourceNotFoundException;
import com.turathna.publishing.mapper.SubmissionCitationMapper;
import com.turathna.publishing.mapper.SubmissionMapper;
import com.turathna.publishing.model.PostSubmission;
import com.turathna.publishing.model.SubmissionStatus;
import com.turathna.publishing.repository.SubmissionRepository;
import com.turathna.publishing.service.ISubmissionService;

@Service
public class SubmissionService implements ISubmissionService {

    private static final int MAX_PAGE_SIZE = 100;

    private final SubmissionRepository submissionRepository;
    private final SubmissionMapper submissionMapper;
    private final SubmissionCitationMapper citationMapper;
    private final ContentDiscoveryClient contentDiscoveryClient;

    public SubmissionService(
            SubmissionRepository submissionRepository,
            SubmissionMapper submissionMapper,
            SubmissionCitationMapper citationMapper,
            ContentDiscoveryClient contentDiscoveryClient) {
        this.submissionRepository = submissionRepository;
        this.submissionMapper = submissionMapper;
        this.citationMapper = citationMapper;
        this.contentDiscoveryClient = contentDiscoveryClient;
    }

    @Override
    @Transactional
    public SubmissionResponse create(Integer authorId, CreateSubmissionDto dto) {
        requirePositive(authorId, "User ID");
        contentDiscoveryClient.verifyPlaceExists(dto.getPlaceId());

        PostSubmission submission = submissionMapper.toEntity(dto);
        submission.setAuthorId(authorId);
        submission.setStatus(SubmissionStatus.PENDING);
        submission.setSubmittedAt(LocalDateTime.now());
        if (dto.getCitations() != null) {
            dto.getCitations().stream()
                    .map(citationMapper::toEntity)
                    .forEach(submission::addCitation);
        }
        return submissionMapper.toResponse(
                submissionRepository.save(submission));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SubmissionResponse> getMySubmissions(
            Integer authorId, int page, int size) {
        requirePositive(authorId, "User ID");
        Pageable pageable = pageable(page, size, Sort.by(Sort.Direction.DESC, "submittedAt"));
        return submissionRepository.findByAuthorId(authorId, pageable)
                .map(submissionMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissionResponse getMySubmission(Integer authorId, Integer id) {
        requirePositive(authorId, "User ID");
        requirePositive(id, "Submission ID");
        PostSubmission submission = submissionRepository
                .findByIdAndAuthorId(id, authorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Submission with ID " + id + " was not found"));
        return submissionMapper.toResponse(submission);
    }

    private Pageable pageable(int page, int size, Sort sort) {
        if (page < 0) {
            throw new BadRequestException("Page must not be negative");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException(
                    "Page size must be between 1 and " + MAX_PAGE_SIZE);
        }
        return PageRequest.of(page, size, sort);
    }

    private void requirePositive(Integer value, String name) {
        if (value == null || value < 1) {
            throw new BadRequestException(name + " must be positive");
        }
    }
}
