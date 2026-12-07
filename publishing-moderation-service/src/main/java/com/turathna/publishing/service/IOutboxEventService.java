package com.turathna.publishing.service;

import com.turathna.publishing.model.PostSubmission;

public interface IOutboxEventService {

    /** Adds an approved-submission event to the outbox for delivery. */
    void enqueueApprovedEvent(PostSubmission submission);
}
