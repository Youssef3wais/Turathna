package com.turathna.travel.mapper;

import org.mapstruct.Mapper;

import com.turathna.travel.dto.visit.*;
import com.turathna.travel.model.Visit;

@Mapper(componentModel = "spring")
public interface VisitMapper {

    VisitResponse toResponse(Visit visit);
}
