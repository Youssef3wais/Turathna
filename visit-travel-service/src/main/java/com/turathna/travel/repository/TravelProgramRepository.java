
package com.turathna.travel.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.turathna.travel.model.TravelProgram;

public interface TravelProgramRepository
        extends JpaRepository<TravelProgram, Integer> {

    Page<TravelProgram> findByCreatorUserId(
            Integer creatorUserId,
            Pageable pageable
    );
}
