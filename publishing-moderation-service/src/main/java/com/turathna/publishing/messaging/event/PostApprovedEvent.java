package com.turathna.publishing.messaging.event;

import java.time.LocalDateTime;
import java.util.List;

public record PostApprovedEvent(
        String eventId,
        String eventType,
        Integer submissionId,
        String title,
        String body,
        Integer placeId,
        Integer authorId,
        LocalDateTime approvedAt,
        List<Citation> citations) {

    public static final String TYPE = "POST_APPROVED";

    public record Citation(String referenceText, String url) {
    }
}
