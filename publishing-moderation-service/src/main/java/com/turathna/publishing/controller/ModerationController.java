package com.turathna.publishing.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.turathna.publishing.dto.PageResponse;
import com.turathna.publishing.dto.moderation.ReviewSubmissionDto;
import com.turathna.publishing.dto.submission.SubmissionResponse;
import com.turathna.publishing.security.JwtUserPrincipal;
import com.turathna.publishing.service.IModerationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/moderation")
@Validated
public class ModerationController {

    private final IModerationService moderationService;

    public ModerationController(IModerationService moderationService) {
        this.moderationService = moderationService;
    }

    @GetMapping("/pending")
    public PageResponse<SubmissionResponse> getPendingSubmissions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<SubmissionResponse> submissions =
                moderationService.getPendingSubmissions(page, size);
        return PageResponse.from(submissions);
    }

    @GetMapping("/submissions/{id}")
    public SubmissionResponse getSubmission(@PathVariable Integer id) {
        return moderationService.getSubmission(id);
    }

    @PatchMapping("/submissions/{id}/approve")
    public ResponseEntity<SubmissionResponse> approve(
            @PathVariable Integer id,
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @Valid @RequestBody(required = false) ReviewSubmissionDto dto) {
        String note = dto == null ? null : dto.getReviewNote();
        return ResponseEntity.ok(
                moderationService.approve(id, principal.userId(), note));
    }

    @PatchMapping("/submissions/{id}/reject")
    public ResponseEntity<SubmissionResponse> reject(
            @PathVariable Integer id,
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @Valid @RequestBody(required = false) ReviewSubmissionDto dto) {
        String note = dto == null ? null : dto.getReviewNote();
        return ResponseEntity.ok(
                moderationService.reject(id, principal.userId(), note));
    }

    @DeleteMapping("/published/posts/{postId}")
    public ResponseEntity<Void> deletePublishedPost(
            @PathVariable Integer postId) {
        moderationService.deletePublishedPost(postId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/published/places/{placeId}")
    public ResponseEntity<Void> deletePublishedPlace(
            @PathVariable Integer placeId) {
        moderationService.deletePublishedPlace(placeId);
        return ResponseEntity.noContent().build();
    }
}
