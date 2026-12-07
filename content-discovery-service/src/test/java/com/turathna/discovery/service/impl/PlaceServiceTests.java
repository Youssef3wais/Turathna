package com.turathna.discovery.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.turathna.discovery.exception.ResourceNotFoundException;
import com.turathna.discovery.model.Place;
import com.turathna.discovery.repository.PlaceRepository;

@ExtendWith(MockitoExtension.class)
class PlaceServiceTests {

    @Mock
    private PlaceRepository placeRepository;

    @InjectMocks
    private PlaceService placeService;

    @Test
    void createsPlace() {
        // Arrange
        Place place = place("The Citadel", "Historic fortress", "Cairo");
        when(placeRepository.save(place)).thenReturn(place);

        // Act
        Place result = placeService.createPlace(place);

        // Assert
        assertSame(place, result);
        verify(placeRepository).save(place);
    }

    @Test
    void updatesExistingPlaceDetails() {
        // Arrange
        Place existingPlace = place("Old title", "Old description", "Old location");
        Place updatedPlace = place("New title", "New description", "New location");
        when(placeRepository.findById(5)).thenReturn(Optional.of(existingPlace));
        when(placeRepository.save(existingPlace)).thenReturn(existingPlace);

        // Act
        Place result = placeService.updatePlace(5, updatedPlace);

        // Assert
        assertSame(existingPlace, result);
        assertEquals("New title", existingPlace.getTitle());
        assertEquals("New description", existingPlace.getDescription());
        assertEquals("New location", existingPlace.getLocation());
        verify(placeRepository).save(existingPlace);
    }

    @Test
    void rejectsUpdateForMissingPlace() {
        // Arrange
        when(placeRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> placeService.updatePlace(999, new Place()));

        // Assert
        assertEquals("Place not found with id: 999", exception.getMessage());
    }

    private Place place(String title, String description, String location) {
        Place place = new Place();
        place.setTitle(title);
        place.setDescription(description);
        place.setLocation(location);
        return place;
    }
}
