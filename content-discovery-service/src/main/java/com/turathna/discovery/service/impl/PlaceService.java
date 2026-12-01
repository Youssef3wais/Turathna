package com.turathna.discovery.service.impl;

import com.turathna.discovery.exception.ResourceNotFoundException;
import com.turathna.discovery.model.Place;
import com.turathna.discovery.repository.PlaceRepository;
import com.turathna.discovery.service.IPlaceService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlaceService implements IPlaceService {

    private final PlaceRepository placeRepository;

    @Override
    @Transactional
    public Place createPlace(Place place) {
        return placeRepository.save(place);
    }

    @Override
    public Place getPlaceById(Integer id) {
        return placeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Place not found with id: " + id));
    }

    @Override
    public Place getPlaceByTitle(String title) {
        return placeRepository.findByTitle(title)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Place not found with title: " + title));
    }

    @Override
    public Page<Place> getAllPlaces(Pageable pageable) {
        return placeRepository.findAll(pageable);
    }

    @Override
    public Page<Place> searchPlaces(String query, Pageable pageable) {
        return placeRepository
                .findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrLocationContainingIgnoreCase(
                        query, query, query, pageable);
    }

    @Override
    @Transactional
    public Place updatePlace(Integer id, Place updatedPlace) {

        Place existingPlace = placeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Place not found with id: " + id));

        existingPlace.setTitle(updatedPlace.getTitle());
        existingPlace.setDescription(updatedPlace.getDescription());
        existingPlace.setLocation(updatedPlace.getLocation());

        return placeRepository.save(existingPlace);
    }

    @Override
    @Transactional
    public void deletePlace(Integer id) {

        Place place = placeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Place not found with id: " + id));

        placeRepository.delete(place);
    }
}
