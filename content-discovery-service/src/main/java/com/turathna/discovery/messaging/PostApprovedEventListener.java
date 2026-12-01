package com.turathna.discovery.messaging;

import java.util.ArrayList;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.turathna.discovery.exception.ResourceNotFoundException;
import com.turathna.discovery.model.Place;
import com.turathna.discovery.model.Post;
import com.turathna.discovery.model.SourceCitation;
import com.turathna.discovery.repository.PlaceRepository;
import com.turathna.discovery.repository.PostRepository;

@Component
public class PostApprovedEventListener {

    private final PostRepository postRepository;
    private final PlaceRepository placeRepository;

    public PostApprovedEventListener(
            PostRepository postRepository,
            PlaceRepository placeRepository) {
        this.postRepository = postRepository;
        this.placeRepository = placeRepository;
    }

    @RabbitListener(queues = DiscoveryMessagingConfiguration.QUEUE)
    @Transactional
    public void onPostApproved(PostApprovedEvent event) {
        validate(event);

        if (postRepository.existsBySourceEventId(event.eventId())) {
            return;
        }

        Place place = placeRepository.findById(event.placeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Place not found with id: " + event.placeId()));

        Post post = new Post();
        post.setTitle(event.title());
        post.setBody(event.body());
        post.setPlace(place);
        post.setSourceEventId(event.eventId());

        var citations = new ArrayList<SourceCitation>(event.citations().size());
        for (PostApprovedEvent.Citation eventCitation : event.citations()) {
            SourceCitation citation = new SourceCitation();
            citation.setReferenceText(eventCitation.referenceText());
            citation.setUrl(eventCitation.url());
            citation.setPost(post);
            citations.add(citation);
        }
        post.setCitations(citations);

        postRepository.save(post);
    }

    private void validate(PostApprovedEvent event) {
        if (event == null
                || !StringUtils.hasText(event.eventId())
                || !PostApprovedEvent.TYPE.equals(event.eventType())
                || event.placeId() == null
                || !StringUtils.hasText(event.title())
                || event.title().length() > 150
                || !StringUtils.hasText(event.body())
                || event.citations() == null) {
            throw new IllegalArgumentException("Invalid approved-post event");
        }

        for (PostApprovedEvent.Citation citation : event.citations()) {
            if (citation == null
                    || !StringUtils.hasText(citation.referenceText())
                    || !StringUtils.hasText(citation.url())
                    || citation.url().length() > 2048) {
                throw new IllegalArgumentException(
                        "Invalid citation in approved-post event");
            }
        }
    }
}
