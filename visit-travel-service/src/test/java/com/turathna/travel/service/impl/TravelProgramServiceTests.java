package com.turathna.travel.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.turathna.travel.client.ContentDiscoveryClient;
import com.turathna.travel.dto.program.CreateProgramDto;
import com.turathna.travel.dto.program.TravelProgramResponse;
import com.turathna.travel.mapper.TravelProgramMapper;
import com.turathna.travel.model.TravelProgram;
import com.turathna.travel.model.TravelProgramPlace;
import com.turathna.travel.repository.TravelProgramRepository;

import static org.mockito.Mockito.mock;

class TravelProgramServiceTests {

    private TravelProgramRepository travelProgramRepository;
    private TravelProgramMapper travelProgramMapper;
    private ContentDiscoveryClient contentDiscoveryClient;
    private TravelProgramService travelProgramService;

    @BeforeEach
    void setUp() {
        travelProgramRepository = mock(TravelProgramRepository.class);
        travelProgramMapper = mock(TravelProgramMapper.class);
        contentDiscoveryClient = mock(ContentDiscoveryClient.class);
        travelProgramService = new TravelProgramService(
                travelProgramRepository,
                travelProgramMapper,
                contentDiscoveryClient);
    }

    @Test
    void createsProgramPreservingRepeatedPlaceIdsAndTheirOrder() {
        // Arrange
        CreateProgramDto request = createRequest(List.of(5, 2, 5));
        TravelProgram program = new TravelProgram();
        TravelProgramResponse expected = new TravelProgramResponse();
        when(travelProgramMapper.toEntity(request)).thenReturn(program);
        when(travelProgramRepository.save(program)).thenReturn(program);
        when(travelProgramMapper.toResponse(program)).thenReturn(expected);

        // Act
        TravelProgramResponse result =
                travelProgramService.createProgram(42, request);

        // Assert
        assertSame(expected, result);
        verify(contentDiscoveryClient).validatePlaceExists(5);
        verify(contentDiscoveryClient).validatePlaceExists(2);
        ArgumentCaptor<TravelProgram> savedProgram =
                ArgumentCaptor.forClass(TravelProgram.class);
        verify(travelProgramRepository).save(savedProgram.capture());

        TravelProgram saved = savedProgram.getValue();
        assertEquals(42, saved.getCreatorUserId());
        assertNotNull(saved.getCreatedAt());
        assertEquals(
                List.of(5, 2, 5),
                saved.getPlaces().stream()
                        .map(TravelProgramPlace::getPlaceId)
                        .toList());
        assertEquals(
                List.of(0, 1, 2),
                saved.getPlaces().stream()
                        .map(TravelProgramPlace::getPosition)
                        .toList());
    }

    @Test
    void rejectsProgramWithMissingPlaceBeforeSavingAnything() {
        // Arrange
        CreateProgramDto request = createRequest(List.of(5, 999999, 2));
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND))
                .when(contentDiscoveryClient).validatePlaceExists(999999);

        // Act
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> travelProgramService.createProgram(42, request));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(travelProgramRepository, never())
                .save(any(TravelProgram.class));
        verify(travelProgramMapper, never()).toEntity(request);
    }

    @Test
    void rejectsUnavailableDiscoveryBeforeSavingAnything() {
        // Arrange
        CreateProgramDto request = createRequest(List.of(5, 2));
        doThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE))
                .when(contentDiscoveryClient).validatePlaceExists(5);

        // Act
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> travelProgramService.createProgram(42, request));

        // Assert
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, error.getStatusCode());
        verify(travelProgramRepository, never())
                .save(any(TravelProgram.class));
        verify(travelProgramMapper, never()).toEntity(request);
    }

    @Test
    void retrievesAllProgramsAsAPage() {
        // Arrange
        PageRequest pageable = PageRequest.of(0, 2);
        TravelProgram program = new TravelProgram();
        TravelProgramResponse response = new TravelProgramResponse();
        when(travelProgramRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(program), pageable, 3));
        when(travelProgramMapper.toResponse(program)).thenReturn(response);

        // Act
        Page<TravelProgramResponse> result =
                travelProgramService.getAllPrograms(pageable);

        // Assert
        assertEquals(List.of(response), result.getContent());
        assertEquals(3, result.getTotalElements());
        verify(travelProgramRepository).findAll(pageable);
    }

    @Test
    void retrievesProgramsByCreatorAsAPage() {
        // Arrange
        int creatorUserId = 42;
        PageRequest pageable = PageRequest.of(1, 1);
        TravelProgram program = new TravelProgram();
        TravelProgramResponse response = new TravelProgramResponse();
        when(travelProgramRepository.findByCreatorUserId(
                creatorUserId, pageable))
                .thenReturn(new PageImpl<>(List.of(program), pageable, 2));
        when(travelProgramMapper.toResponse(program)).thenReturn(response);

        // Act
        Page<TravelProgramResponse> result =
                travelProgramService.getProgramsByCreator(
                        creatorUserId, pageable);

        // Assert
        assertEquals(List.of(response), result.getContent());
        assertEquals(2, result.getTotalElements());
        verify(travelProgramRepository).findByCreatorUserId(
                creatorUserId, pageable);
    }

    @Test
    void retrievesProgramById() {
        // Arrange
        int programId = 7;
        TravelProgram program = new TravelProgram();
        TravelProgramResponse response = new TravelProgramResponse();
        when(travelProgramRepository.findById(programId))
                .thenReturn(Optional.of(program));
        when(travelProgramMapper.toResponse(program)).thenReturn(response);

        // Act
        TravelProgramResponse result =
                travelProgramService.getProgramById(programId);

        // Assert
        assertSame(
                response, result);
    }

    @Test
    void returnsNotFoundForMissingProgramId() {
        // Arrange
        int programId = 999999;
        when(travelProgramRepository.findById(programId))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> travelProgramService.getProgramById(programId));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(travelProgramMapper, never())
                .toResponse(any(TravelProgram.class));
    }

    private CreateProgramDto createRequest(List<Integer> placeIds) {
        CreateProgramDto request = new CreateProgramDto();
        request.setTitle("Historic Cairo");
        request.setDescription("A sample program.");
        request.setPlaceIds(placeIds);
        return request;
    }
}
