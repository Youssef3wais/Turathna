package com.turathna.discovery.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.turathna.discovery.dto.sourcecitation.SourceCitationRequest;
import com.turathna.discovery.dto.sourcecitation.SourceCitationResponse;
import com.turathna.discovery.model.SourceCitation;

@Mapper(componentModel = "spring")
public interface SourceCitationMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "post", ignore = true)
    SourceCitation toEntity(SourceCitationRequest request);

    @Mapping(target = "postId", source = "post.id")
    SourceCitationResponse toResponse(SourceCitation citation);
}
