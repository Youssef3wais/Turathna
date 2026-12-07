package com.turathna.discovery.service.impl;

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
    void createsPostForExistingPlace() {
        Place place = new Place();
        Post post = new Post();
        when(placeRepository.findById(5)).thenReturn(Optional.of(place));
        when(postRepository.save(post)).thenReturn(post);

        Post result = postService.createPost(5, post);

        assertSame(post, result);
        assertSame(place, post.getPlace());
        verify(postRepository).save(post);
    }

    @Test
    void rejectsPostCreationForMissingPlace() {
        when(placeRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> postService.createPost(999, new Post()));

        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void rejectsPostLookupForMissingId() {
        when(postRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> postService.getPostById(999));
    }
}
