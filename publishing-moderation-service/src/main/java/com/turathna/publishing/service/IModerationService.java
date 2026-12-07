package com.turathna.publishing.service;

import org.springframework.data.domain.Page;

import com.turathna.publishing.dto.submission.SubmissionResponse;

public interface IModerationService {

    /** Lists pending submissions in submission order. */
    Page<SubmissionResponse> getPendingSubmissions(int page, int size);

    /** Returns one submission for moderation. */
    SubmissionResponse getSubmission(Integer id);

    /** Approves a pending submission and queues its post-created event. */
    SubmissionResponse approve(Integer id, Integer reviewerId, String reviewNote);

    /** Rejects a pending submission. */
    SubmissionResponse reject(Integer id, Integer reviewerId, String reviewNote);

    /** Deletes a published post from the content and discovery service. */
    void deletePublishedPost(Integer postId);

    /** Deletes a published place from the content and discovery service. */
    void deletePublishedPlace(Integer placeId);
}
