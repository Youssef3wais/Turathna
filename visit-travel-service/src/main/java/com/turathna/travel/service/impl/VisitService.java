
package com.turathna.travel.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.turathna.travel.client.ContentDiscoveryClient;
import com.turathna.travel.dto.visit.MarkVisitDto;
import com.turathna.travel.dto.visit.VisitResponse;
import com.turathna.travel.mapper.VisitMapper;
import com.turathna.travel.model.Visit;
import com.turathna.travel.repository.VisitRepository;
import com.turathna.travel.service.IVisitService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class VisitService implements IVisitService {

    private final VisitRepository visitRepository;
    private final VisitMapper visitMapper;
    private final ContentDiscoveryClient contentDiscoveryClient;

    @Override
    public VisitResponse markPlaceAsVisited(
            Integer userId,
            MarkVisitDto request) {

        // Validate that the place exists in Content & Discovery.
        contentDiscoveryClient.validatePlaceExists(request.getPlaceId());

        Visit visit = new Visit();

        visit.setUserId(userId);
        visit.setPlaceId(request.getPlaceId());
        visit.setVisitDate(LocalDateTime.now());

        Visit savedVisit = visitRepository.save(visit);

        return visitMapper.toResponse(savedVisit);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VisitResponse> getVisitHistory(
            Integer userId,
            Pageable pageable) {

        return visitRepository.findByUserId(userId, pageable)
                .stream()
                .map(visitMapper::toResponse)
                .toList();
    }
}
