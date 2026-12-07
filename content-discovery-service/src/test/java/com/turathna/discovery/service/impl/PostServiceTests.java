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
import com.turathna.discovery.model.Place;
import com.turathna.discovery.model.Post;
import com.turathna.discovery.repository.PlaceRepository;
import com.turathna.discovery.repository.PostRepository;

@ExtendWith(MockitoExtension.class)
class PostServiceTests {

    @Mock
    private PostRepository postRepository;

    @Mock
    private PlaceRepository placeRepository;

    @InjectMocks
    private PostService postService;

    @Test
    void updatesExistingPostAndPersistsChangedFields() {
        // Arrange
        Post existingPost = new Post();
        existingPost.setTitle("Old title");
        existingPost.setBody("Old body");
        Post updatedPost = new Post();
        updatedPost.setTitle("Updated title");
        updatedPost.setBody("Updated body");
        when(postRepository.findById(12)).thenReturn(Optional.of(existingPost));
        when(postRepository.save(existingPost)).thenReturn(existingPost);

        // Act
        Post result = postService.updatePost(12, updatedPost);

        // Assert
        assertSame(existingPost, result);
        assertEquals("Updated title", existingPost.getTitle());
        assertEquals("Updated body", existingPost.getBody());
        verify(postRepository).findById(12);
        verify(postRepository).save(existingPost);
    }

    @Test
    void rejectsUpdatingPostThatDoesNotExist() {
        // Arrange
        when(postRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> postService.updatePost(999, new Post()));

        // Assert
        assertEquals("Post not found with id: 999", exception.getMessage());
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void deletesExistingPost() {
        // Arrange
        Post post = new Post();
        when(postRepository.findById(12)).thenReturn(Optional.of(post));

        // Act
        postService.deletePost(12);

        // Assert
        verify(postRepository).findById(12);
        verify(postRepository).delete(post);
    }

    @Test
    void rejectsDeletingPostThatDoesNotExist() {
        // Arrange
        when(postRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> postService.deletePost(999));

        // Assert
        assertEquals("Post not found with id: 999", exception.getMessage());
        verify(postRepository, never()).delete(any(Post.class));
    }

    @Test
    void retrievesPostsByPlaceWithRequestedPageInformation() {
        // Arrange
        Integer placeId = 5;
        PageRequest pageable = PageRequest.of(1, 2);
        Post firstPost = new Post();
        Post secondPost = new Post();
        Page<Post> expectedPage = new PageImpl<>(
                List.of(firstPost, secondPost), pageable, 5);
        when(placeRepository.existsById(placeId)).thenReturn(true);
        when(postRepository.findByPlaceId(placeId, pageable))
                .thenReturn(expectedPage);

        // Act
        Page<Post> result = postService.getPostsByPlaceId(placeId, pageable);

        // Assert
        assertEquals(List.of(firstPost, secondPost), result.getContent());
        assertEquals(5, result.getTotalElements());
        assertEquals(3, result.getTotalPages());
        assertEquals(1, result.getNumber());
        verify(placeRepository).existsById(placeId);
        verify(postRepository).findByPlaceId(placeId, pageable);
    }

    @Test
    void rejectsPostRetrievalForMissingPlace() {
        // Arrange
        Integer placeId = 999;
        PageRequest pageable = PageRequest.of(0, 2);
        when(placeRepository.existsById(placeId)).thenReturn(false);

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> postService.getPostsByPlaceId(placeId, pageable));

        // Assert
        assertEquals("Place not found with id: 999", exception.getMessage());
        verify(postRepository, never()).findByPlaceId(placeId, pageable);
    }

    @Test
    void createsPostForExistingPlace() {
        // Arrange
        Place place = new Place();
        Post post = new Post();
        when(placeRepository.findById(5)).thenReturn(Optional.of(place));
        when(postRepository.save(post)).thenReturn(post);

        // Act
        Post result = postService.createPost(5, post);

        // Assert
        assertSame(post, result);
        assertSame(place, post.getPlace());
        verify(postRepository).save(post);
    }

    @Test
    void rejectsPostCreationForMissingPlace() {
        // Arrange
        when(placeRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> postService.createPost(999, new Post()));

        // Assert
        assertEquals("Place not found with id: 999", exception.getMessage());
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void rejectsPostLookupForMissingId() {
        // Arrange
        when(postRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> postService.getPostById(999));

        // Assert
        assertEquals("Post not found with id: 999", exception.getMessage());
    }
}
