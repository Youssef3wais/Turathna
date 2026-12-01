package com.turathna.publishing.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.turathna.publishing.messaging.event.PostApprovedEvent;
import com.turathna.publishing.model.PostSubmission;
import com.turathna.publishing.model.SubmissionCitation;

@Mapper(componentModel = "spring")
public interface PostApprovedEventMapper {

    @Mapping(target = "eventId", source = "eventId")
    @Mapping(target = "eventType", constant = PostApprovedEvent.TYPE)
    @Mapping(target = "submissionId", source = "submission.id")
    @Mapping(target = "title", source = "submission.title")
    @Mapping(target = "body", source = "submission.body")
    @Mapping(target = "placeId", source = "submission.placeId")
    @Mapping(target = "authorId", source = "submission.authorId")
    @Mapping(target = "approvedAt", source = "submission.reviewedAt")
    @Mapping(target = "citations", source = "submission.citations")
    PostApprovedEvent toEvent(PostSubmission submission, String eventId);

    PostApprovedEvent.Citation toCitation(SubmissionCitation citation);
}
