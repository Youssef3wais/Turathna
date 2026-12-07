package com.turathna.publishing.service.impl;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.turathna.publishing.messaging.PostApprovedEventPublisher;
import com.turathna.publishing.model.OutboxEvent;
import com.turathna.publishing.model.OutboxStatus;
import com.turathna.publishing.repository.OutboxEventRepository;
import com.turathna.publishing.service.IOutboxDispatcher;

@Component
public class OutboxDispatcher implements IOutboxDispatcher {

    private static final Logger log =
            LoggerFactory.getLogger(OutboxDispatcher.class);

    private final OutboxEventRepository outboxEventRepository;
    private final PostApprovedEventPublisher eventPublisher;

    public OutboxDispatcher(
            OutboxEventRepository outboxEventRepository,
            PostApprovedEventPublisher eventPublisher) {
        this.outboxEventRepository = outboxEventRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Scheduled(fixedDelayString = "${outbox.dispatch-delay-ms:5000}")
    public void dispatchPendingEvents() {
        for (OutboxEvent event : outboxEventRepository
                .findTop50ByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING)) {
            try {
                eventPublisher.publish(event);
                event.setStatus(OutboxStatus.PUBLISHED);
                event.setPublishedAt(LocalDateTime.now());
                outboxEventRepository.save(event);
            } catch (RuntimeException ex) {
                log.warn(
                        "Could not publish outbox event {}; it will be retried",
                        event.getId(),
                        ex);
                return;
            }
        }
    }
}
