package com.turathna.travel.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import org.mapstruct.factory.Mappers;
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
    void returnsEmptyPageWhenNoTravelProgramsExist() {
        // Arrange
        PageRequest pageable = PageRequest.of(0, 2);
        when(travelProgramRepository.findAll(pageable))
                .thenReturn(Page.empty(pageable));

        // Act
        Page<TravelProgramResponse> result =
                travelProgramService.getAllPrograms(pageable);

        // Assert
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getTotalPages());
        verify(travelProgramRepository).findAll(pageable);
        verify(travelProgramMapper, never())
                .toResponse(any(TravelProgram.class));
    }

    @Test
    void mapsMultipleProgramsWithOrderedRepeatedPlaceIds() {
        // Arrange
        PageRequest pageable = PageRequest.of(1, 2);

        TravelProgram firstProgram = new TravelProgram();
        firstProgram.setId(11);
        firstProgram.setTitle("First program");
        TravelProgramPlace firstPlaceAtPositionOne = new TravelProgramPlace();
        firstPlaceAtPositionOne.setPlaceId(2);
        firstPlaceAtPositionOne.setPosition(1);
        TravelProgramPlace firstPlaceAtPositionZero = new TravelProgramPlace();
        firstPlaceAtPositionZero.setPlaceId(5);
        firstPlaceAtPositionZero.setPosition(0);
        TravelProgramPlace repeatedFirstPlace = new TravelProgramPlace();
        repeatedFirstPlace.setPlaceId(5);
        repeatedFirstPlace.setPosition(2);
        firstProgram.setPlaces(List.of(
                firstPlaceAtPositionOne,
                firstPlaceAtPositionZero,
                repeatedFirstPlace));

        TravelProgram secondProgram = new TravelProgram();
        secondProgram.setId(12);
        secondProgram.setTitle("Second program");
        TravelProgramPlace secondPlaceAtPositionOne = new TravelProgramPlace();
        secondPlaceAtPositionOne.setPlaceId(3);
        secondPlaceAtPositionOne.setPosition(1);
        TravelProgramPlace secondPlaceAtPositionZero = new TravelProgramPlace();
        secondPlaceAtPositionZero.setPlaceId(8);
        secondPlaceAtPositionZero.setPosition(0);
        secondProgram.setPlaces(List.of(
                secondPlaceAtPositionOne,
                secondPlaceAtPositionZero));

        TravelProgramMapper actualMapper =
                Mappers.getMapper(TravelProgramMapper.class);
        TravelProgramService serviceWithActualMapper =
                new TravelProgramService(
                        travelProgramRepository,
                        actualMapper,
                        contentDiscoveryClient);
        when(travelProgramRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(
                        List.of(firstProgram, secondProgram), pageable, 5));

        // Act
        Page<TravelProgramResponse> result =
                serviceWithActualMapper.getAllPrograms(pageable);

        // Assert
        assertEquals(List.of(11, 12),
                result.getContent().stream()
                        .map(TravelProgramResponse::getId)
                        .toList());
        assertEquals(
                List.of(List.of(5, 2, 5), List.of(8, 3)),
                result.getContent().stream()
                        .map(TravelProgramResponse::getPlaceIds)
                        .toList());
        assertEquals(5, result.getTotalElements());
        assertEquals(3, result.getTotalPages());
        assertEquals(1, result.getNumber());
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
