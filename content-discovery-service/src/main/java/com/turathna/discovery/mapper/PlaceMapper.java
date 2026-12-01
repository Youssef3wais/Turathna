package com.turathna.discovery.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.turathna.discovery.dto.place.PlaceRequest;
import com.turathna.discovery.dto.place.PlaceResponse;
import com.turathna.discovery.model.Place;

@Mapper(componentModel = "spring")
public interface PlaceMapper {


    //when creating we dont need to provide either id or posts
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "posts", ignore = true)
    Place toEntity(PlaceRequest request);

    
    PlaceResponse toResponse(Place place);
}
