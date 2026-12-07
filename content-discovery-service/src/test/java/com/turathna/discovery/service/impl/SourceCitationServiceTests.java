package com.turathna.discovery.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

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
    void updatesExistingCitationAndPersistsChangedFields() {
        // Arrange
        SourceCitation existingCitation = new SourceCitation();
        existingCitation.setReferenceText("Old reference");
        existingCitation.setUrl("https://example.test/old");
        SourceCitation updatedCitation = new SourceCitation();
        updatedCitation.setReferenceText("Updated reference");
        updatedCitation.setUrl("https://example.test/updated");
        when(sourceCitationRepository.findById(8))
                .thenReturn(Optional.of(existingCitation));
        when(sourceCitationRepository.save(existingCitation))
                .thenReturn(existingCitation);

        // Act
        SourceCitation result =
                sourceCitationService.updateSourceCitation(8, updatedCitation);

        // Assert
        assertSame(existingCitation, result);
        assertEquals("Updated reference", existingCitation.getReferenceText());
        assertEquals("https://example.test/updated", existingCitation.getUrl());
        verify(sourceCitationRepository).findById(8);
        verify(sourceCitationRepository).save(existingCitation);
    }

    @Test
    void rejectsUpdatingCitationThatDoesNotExist() {
        // Arrange
        when(sourceCitationRepository.findById(999))
                .thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> sourceCitationService.updateSourceCitation(
                        999, new SourceCitation()));

        // Assert
        assertEquals("Source citation not found with id: 999",
                exception.getMessage());
        verify(sourceCitationRepository, never())
                .save(any(SourceCitation.class));
    }

    @Test
    void deletesExistingCitation() {
        // Arrange
        SourceCitation citation = new SourceCitation();
        when(sourceCitationRepository.findById(8))
                .thenReturn(Optional.of(citation));

        // Act
        sourceCitationService.deleteSourceCitation(8);

        // Assert
        verify(sourceCitationRepository).findById(8);
        verify(sourceCitationRepository).delete(citation);
    }

    @Test
    void rejectsDeletingCitationThatDoesNotExist() {
        // Arrange
        when(sourceCitationRepository.findById(999))
                .thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> sourceCitationService.deleteSourceCitation(999));

        // Assert
        assertEquals("Source citation not found with id: 999",
                exception.getMessage());
        verify(sourceCitationRepository, never())
                .delete(any(SourceCitation.class));
    }

    @Test
    void retrievesCitationsByPostWithRequestedPageInformation() {
        // Arrange
        Integer postId = 7;
        PageRequest pageable = PageRequest.of(1, 2);
        SourceCitation firstCitation = new SourceCitation();
        SourceCitation secondCitation = new SourceCitation();
        Page<SourceCitation> expectedPage = new PageImpl<>(
                List.of(firstCitation, secondCitation), pageable, 5);
        when(postRepository.existsById(postId)).thenReturn(true);
        when(sourceCitationRepository.findByPostId(postId, pageable))
                .thenReturn(expectedPage);

        // Act
        Page<SourceCitation> result =
                sourceCitationService.getSourceCitationsByPostId(
                        postId, pageable);

        // Assert
        assertEquals(List.of(firstCitation, secondCitation), result.getContent());
        assertEquals(5, result.getTotalElements());
        assertEquals(3, result.getTotalPages());
        assertEquals(1, result.getNumber());
        verify(postRepository).existsById(postId);
        verify(sourceCitationRepository).findByPostId(postId, pageable);
    }

    @Test
    void rejectsCitationRetrievalForMissingPost() {
        // Arrange
        Integer postId = 999;
        PageRequest pageable = PageRequest.of(0, 2);
        when(postRepository.existsById(postId)).thenReturn(false);

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> sourceCitationService.getSourceCitationsByPostId(
                        postId, pageable));

        // Assert
        assertEquals("Post not found with id: 999", exception.getMessage());
        verify(sourceCitationRepository, never())
                .findByPostId(postId, pageable);
    }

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
