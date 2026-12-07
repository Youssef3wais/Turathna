package com.turathna.publishing.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.turathna.publishing.dto.PageResponse;
import com.turathna.publishing.dto.submission.CreateSubmissionDto;
import com.turathna.publishing.dto.submission.SubmissionResponse;
import com.turathna.publishing.security.JwtUserPrincipal;
import com.turathna.publishing.service.ISubmissionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/submissions")
@Validated
public class SubmissionController {

    private final ISubmissionService submissionService;

    public SubmissionController(ISubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping
    public ResponseEntity<SubmissionResponse> create(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @Valid @RequestBody CreateSubmissionDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(submissionService.create(principal.userId(), dto));
    }

    @GetMapping("/me")
    public PageResponse<SubmissionResponse> getMySubmissions(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<SubmissionResponse> submissions =
                submissionService.getMySubmissions(principal.userId(), page, size);
        return PageResponse.from(submissions);
    }

    @GetMapping("/me/{id}")
    public SubmissionResponse getMySubmission(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @PathVariable Integer id) {
        return submissionService.getMySubmission(principal.userId(), id);
    }
}
