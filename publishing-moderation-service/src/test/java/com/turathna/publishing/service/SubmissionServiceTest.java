package com.turathna.publishing.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.turathna.publishing.client.ContentDiscoveryClient;
import com.turathna.publishing.dto.submission.CreateSubmissionDto;
import com.turathna.publishing.exception.ResourceNotFoundException;
import com.turathna.publishing.mapper.SubmissionCitationMapper;
import com.turathna.publishing.mapper.SubmissionMapper;
import com.turathna.publishing.model.PostSubmission;
import com.turathna.publishing.repository.SubmissionRepository;
import com.turathna.publishing.service.impl.SubmissionService;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceTest {

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private SubmissionMapper submissionMapper;

    @Mock
    private SubmissionCitationMapper citationMapper;

    @Mock
    private ContentDiscoveryClient contentDiscoveryClient;

    private SubmissionService submissionService;

    @BeforeEach
    void setUp() {
        submissionService = new SubmissionService(
                submissionRepository,
                submissionMapper,
                citationMapper,
                contentDiscoveryClient);
    }

    @Test
    void missingPlacePreventsSubmissionFromBeingPersisted() {
        CreateSubmissionDto dto = new CreateSubmissionDto();
        dto.setPlaceId(999999);
        doThrow(new ResourceNotFoundException("Place was not found"))
                .when(contentDiscoveryClient)
                .verifyPlaceExists(999999);

        assertThrows(
                ResourceNotFoundException.class,
                () -> submissionService.create(12, dto));

        verify(submissionRepository, never()).save(
                org.mockito.ArgumentMatchers.any(PostSubmission.class));
    }
}
