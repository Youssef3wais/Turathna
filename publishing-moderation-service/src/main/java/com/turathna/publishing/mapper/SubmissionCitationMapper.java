package com.turathna.publishing.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.turathna.publishing.dto.submission.SubmissionCitationDto;
import com.turathna.publishing.model.SubmissionCitation;

@Mapper(componentModel = "spring")
public interface SubmissionCitationMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "submission", ignore = true)
    SubmissionCitation toEntity(SubmissionCitationDto dto);

    SubmissionCitationDto toDto(SubmissionCitation citation);
}
