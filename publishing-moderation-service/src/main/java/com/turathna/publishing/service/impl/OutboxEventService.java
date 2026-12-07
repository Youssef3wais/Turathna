package com.turathna.publishing.service.impl;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.turathna.publishing.mapper.PostApprovedEventMapper;
import com.turathna.publishing.messaging.event.PostApprovedEvent;
import com.turathna.publishing.model.OutboxEvent;
import com.turathna.publishing.model.OutboxStatus;
import com.turathna.publishing.model.PostSubmission;
import com.turathna.publishing.repository.OutboxEventRepository;
import com.turathna.publishing.service.IOutboxEventService;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
public class OutboxEventService implements IOutboxEventService {

    private final OutboxEventRepository outboxEventRepository;
    private final PostApprovedEventMapper eventMapper;
    private final ObjectMapper objectMapper;

    public OutboxEventService(
            OutboxEventRepository outboxEventRepository,
            PostApprovedEventMapper eventMapper,
            ObjectMapper objectMapper) {
        this.outboxEventRepository = outboxEventRepository;
        this.eventMapper = eventMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueueApprovedEvent(PostSubmission submission) {
        String eventId = UUID.randomUUID().toString();
        PostApprovedEvent event = eventMapper.toEvent(submission, eventId);
        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setId(eventId);
        outboxEvent.setEventType(PostApprovedEvent.TYPE);
        outboxEvent.setPayload(serialize(event));
        outboxEvent.setCreatedAt(LocalDateTime.now());
        outboxEvent.setStatus(OutboxStatus.PENDING);
        outboxEventRepository.save(outboxEvent);
    }

    private String serialize(PostApprovedEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JacksonException ex) {
            throw new IllegalStateException(
                    "Could not serialize approved-post event", ex);
        }
    }
}
