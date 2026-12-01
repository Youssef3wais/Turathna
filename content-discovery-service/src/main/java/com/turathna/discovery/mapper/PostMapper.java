package com.turathna.discovery.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapping;

import com.turathna.discovery.dto.post.PostRequest;
import com.turathna.discovery.dto.post.PostResponse;
import com.turathna.discovery.model.Post;

@Mapper(componentModel = "spring")
public interface PostMapper {

    @BeanMapping(ignoreUnmappedSourceProperties = "placeId")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "place", ignore = true)
    @Mapping(target = "citations", ignore = true)
    Post toEntity(PostRequest request);

    @Mapping(target = "placeId", source = "place.id")
    PostResponse toResponse(Post post);
}
