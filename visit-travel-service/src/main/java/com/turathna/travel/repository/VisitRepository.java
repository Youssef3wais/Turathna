package com.turathna.travel.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.turathna.travel.model.Visit;

public interface VisitRepository extends JpaRepository<Visit, Long> {

    List<Visit> findByUserId(Integer userId, Pageable pageable);

}
