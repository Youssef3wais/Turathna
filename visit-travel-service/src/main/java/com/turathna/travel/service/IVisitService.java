package com.turathna.travel.service;

import java.util.List;

import org.springframework.data.domain.Pageable;

import com.turathna.travel.dto.visit.MarkVisitDto;
import com.turathna.travel.dto.visit.VisitResponse;

public interface IVisitService {

    VisitResponse markPlaceAsVisited(
            Integer userId,
            MarkVisitDto request
    );

    List<VisitResponse> getVisitHistory(
            Integer userId,
            Pageable pageable
    );
}
