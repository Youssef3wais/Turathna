package com.turathna.discovery.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.turathna.discovery.model.Place;

public interface IPlaceService {

    Place createPlace(Place place);

    Place getPlaceById(Integer id);

    Place getPlaceByTitle(String title);

    Page<Place> getAllPlaces(Pageable pageable);

    Page<Place> searchPlaces(String query, Pageable pageable);

    Place updatePlace(Integer id, Place updatedPlace);

    void deletePlace(Integer id);
}