package com.turathna.publishing.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.turathna.publishing.dto.submission.CreateSubmissionDto;
import com.turathna.publishing.dto.submission.SubmissionResponse;
import com.turathna.publishing.model.PostSubmission;

@Mapper(componentModel = "spring", uses = SubmissionCitationMapper.class)
public interface SubmissionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "authorId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "submittedAt", ignore = true)
    @Mapping(target = "reviewedAt", ignore = true)
    @Mapping(target = "reviewerId", ignore = true)
    @Mapping(target = "reviewNote", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "citations", ignore = true)
    PostSubmission toEntity(CreateSubmissionDto dto);

    SubmissionResponse toResponse(PostSubmission submission);
}
