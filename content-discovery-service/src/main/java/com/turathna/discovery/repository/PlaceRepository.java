package com.turathna.discovery.repository;

import com.turathna.discovery.model.Place;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


public interface PlaceRepository extends JpaRepository<Place, Integer> {
    Optional<Place> findByTitle(String title);

    Page<Place> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrLocationContainingIgnoreCase(
            String title, String description, String location, Pageable pageable);
}
