package com.turathna.publishing.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.turathna.publishing.model.OutboxEvent;
import com.turathna.publishing.model.OutboxStatus;

public interface OutboxEventRepository
        extends JpaRepository<OutboxEvent, String> {

    List<OutboxEvent> findTop50ByStatusOrderByCreatedAtAsc(OutboxStatus status);
}
