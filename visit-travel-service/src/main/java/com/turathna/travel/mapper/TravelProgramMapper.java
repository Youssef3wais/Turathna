package com.turathna.travel.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import com.turathna.travel.dto.program.*;
import com.turathna.travel.model.TravelProgram;
import com.turathna.travel.model.TravelProgramPlace;

@Mapper(componentModel = "spring")
public interface TravelProgramMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "creatorUserId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "places", ignore = true)
    TravelProgram toEntity(CreateProgramDto dto);

    @Mapping(
        target = "placeIds",
        source = "places",
        qualifiedByName = "toPlaceIds"
    )
    TravelProgramResponse toResponse(TravelProgram program);

    @Named("toPlaceIds")
    default List<Integer> toPlaceIds(List<TravelProgramPlace> places) {

        if (places == null) {
            return List.of();
        }

        return places.stream()
                .sorted((first, second) ->
                        first.getPosition().compareTo(second.getPosition()))
                .map(TravelProgramPlace::getPlaceId)
                .toList();
    }
}
