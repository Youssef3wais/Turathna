package com.turathna.discovery.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.turathna.discovery.exception.ResourceNotFoundException;
import com.turathna.discovery.model.Post;
import com.turathna.discovery.model.SourceCitation;
import com.turathna.discovery.repository.PostRepository;
import com.turathna.discovery.repository.SourceCitationRepository;

@ExtendWith(MockitoExtension.class)
class SourceCitationServiceTests {

    @Mock
    private SourceCitationRepository sourceCitationRepository;

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private SourceCitationService sourceCitationService;

    @Test
    void createsCitationForExistingPost() {
        // Arrange
        Post post = new Post();
        SourceCitation citation = new SourceCitation();
        when(postRepository.findById(7)).thenReturn(Optional.of(post));
        when(sourceCitationRepository.save(citation)).thenReturn(citation);

        // Act
        SourceCitation result =
                sourceCitationService.createSourceCitation(7, citation);

        // Assert
        assertSame(citation, result);
        assertSame(post, citation.getPost());
        verify(sourceCitationRepository).save(citation);
    }

    @Test
    void rejectsCitationCreationForMissingPost() {
        // Arrange
        when(postRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> sourceCitationService.createSourceCitation(
                        999, new SourceCitation()));

        // Assert
        assertEquals("Post not found with id: 999", exception.getMessage());
        verify(sourceCitationRepository, never())
                .save(any(SourceCitation.class));
    }

    @Test
    void rejectsCitationLookupForMissingId() {
        // Arrange
        when(sourceCitationRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> sourceCitationService.getSourceCitationById(999));

        // Assert
        assertEquals("Source citation not found with id: 999",
                exception.getMessage());
    }
}
