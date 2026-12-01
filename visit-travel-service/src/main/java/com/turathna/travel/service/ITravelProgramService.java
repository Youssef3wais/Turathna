
package com.turathna.travel.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.turathna.travel.dto.program.*;

public interface ITravelProgramService {

    TravelProgramResponse createProgram(
            Integer creatorUserId,
            CreateProgramDto request
    );

    Page<TravelProgramResponse> getAllPrograms(Pageable pageable);

    Page<TravelProgramResponse> getProgramsByCreator(
            Integer creatorUserId,
            Pageable pageable
    );

    TravelProgramResponse getProgramById(Integer programId);
}
