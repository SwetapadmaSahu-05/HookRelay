package com.hookrelay.repository;

import com.hookrelay.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {

    Optional<OutboxEvent> findByEvent_EventId(UUID eventId);

    List<OutboxEvent> findByStatusOrderByCreatedAtAsc(
            OutboxEvent.OutboxStatus status
    );
}