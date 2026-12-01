package com.turathna.travel.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.turathna.travel.model.TravelProgramPlace;

public interface TravelProgramPlaceRepository
        extends JpaRepository<TravelProgramPlace, Integer> {

    List<TravelProgramPlace> findByTravelProgram_IdOrderByPositionAsc(
            Integer travelProgramId
    );
}
