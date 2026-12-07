package com.turathna.travel.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.turathna.travel.client.ContentDiscoveryClient;
import com.turathna.travel.dto.visit.MarkVisitDto;
import com.turathna.travel.dto.visit.VisitResponse;
import com.turathna.travel.mapper.VisitMapper;
import com.turathna.travel.model.Visit;
import com.turathna.travel.repository.VisitRepository;

import static org.mockito.Mockito.mock;

class VisitServiceTests {

    private VisitRepository visitRepository;
    private VisitMapper visitMapper;
    private ContentDiscoveryClient contentDiscoveryClient;
    private VisitService visitService;

    @BeforeEach
    void setUp() {
        visitRepository = mock(VisitRepository.class);
        visitMapper = mock(VisitMapper.class);
        contentDiscoveryClient = mock(ContentDiscoveryClient.class);
        visitService = new VisitService(
                visitRepository, visitMapper, contentDiscoveryClient);
    }

    @Test
    void marksAnExistingPlaceAsVisited() {
        // Arrange
        MarkVisitDto request = new MarkVisitDto();
        request.setPlaceId(5);
        VisitResponse expected = new VisitResponse();
        when(visitRepository.save(any(Visit.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(visitMapper.toResponse(any(Visit.class))).thenReturn(expected);

        // Act
        VisitResponse result = visitService.markPlaceAsVisited(42, request);

        // Assert
        assertSame(expected, result);
        verify(contentDiscoveryClient).validatePlaceExists(5);
        ArgumentCaptor<Visit> visitCaptor = ArgumentCaptor.forClass(Visit.class);
        verify(visitRepository).save(visitCaptor.capture());
        assertEquals(42, visitCaptor.getValue().getUserId());
        assertEquals(5, visitCaptor.getValue().getPlaceId());
        assertNotNull(visitCaptor.getValue().getVisitDate());
    }

    @Test
    void rejectsMissingPlaceWithoutSavingVisit() {
        // Arrange
        MarkVisitDto request = new MarkVisitDto();
        request.setPlaceId(999999);
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND))
                .when(contentDiscoveryClient).validatePlaceExists(999999);

        // Act
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> visitService.markPlaceAsVisited(42, request));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    void doesNotSaveVisitWhenDiscoveryServiceIsUnavailable() {
        // Arrange
        MarkVisitDto request = new MarkVisitDto();
        request.setPlaceId(5);
        doThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE))
                .when(contentDiscoveryClient).validatePlaceExists(5);

        // Act
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> visitService.markPlaceAsVisited(42, request));

        // Assert
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, error.getStatusCode());
        verify(visitRepository, never()).save(any(Visit.class));
    }

    @Test
    void returnsVisitHistoryUsingTheRequestedPageable() {
        // Arrange
        int userId = 42;
        PageRequest pageable = PageRequest.of(1, 2);
        Visit first = new Visit();
        Visit second = new Visit();
        VisitResponse firstResponse = new VisitResponse();
        VisitResponse secondResponse = new VisitResponse();
        when(visitRepository.findByUserId(userId, pageable))
                .thenReturn(List.of(first, second));
        when(visitMapper.toResponse(first)).thenReturn(firstResponse);
        when(visitMapper.toResponse(second)).thenReturn(secondResponse);

        // Act
        List<VisitResponse> result =
                visitService.getVisitHistory(userId, pageable);

        // Assert
        assertEquals(List.of(firstResponse, secondResponse), result);
        verify(visitRepository).findByUserId(userId, pageable);
    }

    @Test
    void returnsEmptyVisitHistoryForRequestedPage() {
        // Arrange
        int userId = 42;
        PageRequest pageable = PageRequest.of(2, 5);
        when(visitRepository.findByUserId(userId, pageable))
                .thenReturn(List.of());

        // Act
        List<VisitResponse> result =
                visitService.getVisitHistory(userId, pageable);

        // Assert
        assertTrue(result.isEmpty());
        verify(visitRepository).findByUserId(userId, pageable);
    }
}
