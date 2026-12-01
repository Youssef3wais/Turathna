package com.turathna.discovery.controller;

import com.turathna.discovery.dto.place.PlaceRequest;
import com.turathna.discovery.dto.place.PlaceResponse;
import com.turathna.discovery.mapper.PlaceMapper;
import com.turathna.discovery.model.Place;
import com.turathna.discovery.service.IPlaceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/places")
@RequiredArgsConstructor
public class PlaceController {
    private final IPlaceService placeService;
    private final PlaceMapper placeMapper;

    // Create a new place
    @PostMapping("/create")
    public ResponseEntity<PlaceResponse> createPlace(@Valid @RequestBody PlaceRequest request) {

        Place place = placeMapper.toEntity(request);

        Place createdPlace = placeService.createPlace(place);

        PlaceResponse response = placeMapper.toResponse(createdPlace);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get a place by its ID
    @GetMapping("/{id}")
    public ResponseEntity<PlaceResponse> getPlaceById(@PathVariable Integer id) {

        Place place = placeService.getPlaceById(id);

        return ResponseEntity.ok(placeMapper.toResponse(place));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<PlaceResponse>> searchPlaces(
            @RequestParam String query,
            Pageable pageable) {

        if (query.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Search query must not be blank");
        }

        Page<PlaceResponse> response = placeService
                .searchPlaces(query.trim(), pageable)
                .map(placeMapper::toResponse);

        return ResponseEntity.ok(response);
    }

    // Get a place by its title
    @GetMapping("/title/{title}")
    public ResponseEntity<PlaceResponse> getPlaceByTitle(
            @PathVariable String title) {

        Place place = placeService.getPlaceByTitle(title);

        return ResponseEntity.ok(placeMapper.toResponse(place));
    }

    // Get all places with pagination
    @GetMapping
    public ResponseEntity<Page<PlaceResponse>> getAllPlaces(
            Pageable pageable) {

        Page<PlaceResponse> response = placeService
                .getAllPlaces(pageable)
                .map(placeMapper::toResponse);

        return ResponseEntity.ok(response);
    }

    // Update an existing place
    @PutMapping("/{id}")
    public ResponseEntity<PlaceResponse> updatePlace(
            @PathVariable Integer id,
            @Valid @RequestBody PlaceRequest request) {

        Place updatedPlace = placeMapper.toEntity(request);

        Place savedPlace = placeService.updatePlace(id, updatedPlace);

        return ResponseEntity.ok(placeMapper.toResponse(savedPlace));
    }

    // Delete a place
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlace(
            @PathVariable Integer id) {

        placeService.deletePlace(id);

        return ResponseEntity.noContent().build();
    }
}
