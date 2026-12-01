package com.turathna.discovery.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.turathna.discovery.exception.ResourceNotFoundException;
import com.turathna.discovery.model.Place;
import com.turathna.discovery.model.Post;
import com.turathna.discovery.repository.PlaceRepository;
import com.turathna.discovery.repository.PostRepository;

@ExtendWith(MockitoExtension.class)
class PostApprovedEventListenerTests {

    @Mock
    private PostRepository postRepository;

    @Mock
    private PlaceRepository placeRepository;

    @InjectMocks
    private PostApprovedEventListener listener;

    @Test
    void createsPostWithCitationsForApprovedEvent() {
        Place place = new Place();
        place.setId(5);
        when(postRepository.existsBySourceEventId("event-1")).thenReturn(false);
        when(placeRepository.findById(5)).thenReturn(Optional.of(place));
        when(postRepository.save(any(Post.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        listener.onPostApproved(approvedEvent());

        ArgumentCaptor<Post> postCaptor = ArgumentCaptor.forClass(Post.class);
        verify(postRepository).save(postCaptor.capture());
        Post savedPost = postCaptor.getValue();

        assertEquals("The museum's history", savedPost.getTitle());
        assertEquals("A cited account of the museum.", savedPost.getBody());
        assertEquals("event-1", savedPost.getSourceEventId());
        assertSame(place, savedPost.getPlace());
        assertEquals(1, savedPost.getCitations().size());
        assertEquals("Museum archive", savedPost.getCitations().get(0).getReferenceText());
        assertEquals("https://example.test/museum", savedPost.getCitations().get(0).getUrl());
        assertSame(savedPost, savedPost.getCitations().get(0).getPost());
    }

    @Test
    void ignoresRedeliveredEvent() {
        when(postRepository.existsBySourceEventId("event-1")).thenReturn(true);

        listener.onPostApproved(approvedEvent());

        verify(postRepository, never()).save(any(Post.class));
        verify(placeRepository, never()).findById(5);
    }

    @Test
    void rejectsApprovedEventForMissingPlace() {
        when(postRepository.existsBySourceEventId("event-1")).thenReturn(false);
        when(placeRepository.findById(5)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> listener.onPostApproved(approvedEvent()));

        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void rejectsEventWithUnexpectedType() {
        PostApprovedEvent event = new PostApprovedEvent(
                "event-1",
                "POST_REJECTED",
                17,
                "The museum's history",
                "A cited account of the museum.",
                5,
                9,
                LocalDateTime.of(2026, 12, 1, 10, 0),
                List.of(new PostApprovedEvent.Citation(
                        "Museum archive", "https://example.test/museum")));

        assertThrows(IllegalArgumentException.class,
                () -> listener.onPostApproved(event));

        verify(postRepository, never()).save(any(Post.class));
        verify(placeRepository, never()).findById(5);
    }

    private PostApprovedEvent approvedEvent() {
        return new PostApprovedEvent(
                "event-1",
                PostApprovedEvent.TYPE,
                17,
                "The museum's history",
                "A cited account of the museum.",
                5,
                9,
                LocalDateTime.of(2026, 12, 1, 10, 0),
                List.of(new PostApprovedEvent.Citation(
                        "Museum archive", "https://example.test/museum")));
    }
}
