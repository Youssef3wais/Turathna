package com.turathna.travel.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.turathna.travel.client.ContentDiscoveryClient;
import com.turathna.travel.dto.program.CreateProgramDto;
import com.turathna.travel.dto.program.TravelProgramResponse;
import com.turathna.travel.mapper.TravelProgramMapper;
import com.turathna.travel.model.TravelProgram;
import com.turathna.travel.model.TravelProgramPlace;
import com.turathna.travel.repository.TravelProgramRepository;
import com.turathna.travel.service.ITravelProgramService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class TravelProgramService implements ITravelProgramService {

    private final TravelProgramRepository travelProgramRepository;
    private final TravelProgramMapper travelProgramMapper;
    private final ContentDiscoveryClient contentDiscoveryClient;

    @Override
    public TravelProgramResponse createProgram(
            Integer creatorUserId,
            CreateProgramDto request) {

        // Validate every distinct place ID before creating the program.
        LinkedHashSet<Integer> uniquePlaceIds =
                new LinkedHashSet<>(request.getPlaceIds());

        for (Integer placeId : uniquePlaceIds) {
            contentDiscoveryClient.validatePlaceExists(placeId);
        }

        // All places exist. Now create the program.
        TravelProgram program = travelProgramMapper.toEntity(request);

        program.setCreatorUserId(creatorUserId);
        program.setCreatedAt(LocalDateTime.now());
        program.setPlaces(new ArrayList<>());

        // Preserve the original order and repeated place IDs.
        for (int position = 0;
                position < request.getPlaceIds().size();
                position++) {

            Integer placeId = request.getPlaceIds().get(position);

            TravelProgramPlace programPlace = new TravelProgramPlace();

            programPlace.setTravelProgram(program);
            programPlace.setPlaceId(placeId);
            programPlace.setPosition(position);

            program.getPlaces().add(programPlace);
        }

        TravelProgram savedProgram =
                travelProgramRepository.save(program);

        return travelProgramMapper.toResponse(savedProgram);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TravelProgramResponse> getAllPrograms(Pageable pageable) {

        return travelProgramRepository.findAll(pageable)
                .map(travelProgramMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TravelProgramResponse> getProgramsByCreator(
            Integer creatorUserId,
            Pageable pageable) {

        return travelProgramRepository
                .findByCreatorUserId(creatorUserId, pageable)
                .map(travelProgramMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public TravelProgramResponse getProgramById(Integer programId) {

        TravelProgram program = travelProgramRepository.findById(programId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Travel program not found"
                ));

        return travelProgramMapper.toResponse(program);
    }
}
