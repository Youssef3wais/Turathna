package com.turathna.discovery.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.turathna.discovery.model.Place;
import com.turathna.discovery.model.Post;
import com.turathna.discovery.repository.PlaceRepository;
import com.turathna.discovery.repository.PostRepository;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:approved-event-test;DB_CLOSE_DELAY=-1",
        "spring.sql.init.mode=never"
})
class PostApprovedEventPersistenceIntegrationTests {

    @Autowired
    private JacksonJsonMessageConverter messageConverter;

    @Autowired
    private PostApprovedEventListener eventListener;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private PostRepository postRepository;

    @Test
    @Transactional
    void convertsApprovedEventAndPersistsPostAndCitation() {
        Place place = new Place();
        place.setTitle("Integration museum");
        place = placeRepository.save(place);
        String payload = """
                {
                  "eventId": "integration-event-1",
                  "eventType": "POST_APPROVED",
                  "submissionId": 17,
                  "title": "The museum's history",
                  "body": "A cited account of the museum.",
                  "placeId": %d,
                  "authorId": 9,
                  "approvedAt": "2026-12-01T10:00:00",
                  "citations": [
                    {
                      "referenceText": "Museum archive",
                      "url": "https://example.test/museum"
                    }
                  ]
                }
                """.formatted(place.getId());
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        properties.setInferredArgumentType(PostApprovedEvent.class);
        Message message = new Message(
                payload.getBytes(StandardCharsets.UTF_8), properties);

        PostApprovedEvent event = (PostApprovedEvent) messageConverter
                .fromMessage(message);
        eventListener.onPostApproved(event);

        Optional<Post> savedPost = postRepository.findAll().stream()
                .filter(post -> "integration-event-1".equals(
                        post.getSourceEventId()))
                .findFirst();
        assertNotNull(savedPost.orElse(null));
        assertEquals("The museum's history", savedPost.orElseThrow().getTitle());
        assertEquals(1, savedPost.orElseThrow().getCitations().size());
        assertEquals(
                "Museum archive",
                savedPost.orElseThrow().getCitations().get(0).getReferenceText());
    }
}
