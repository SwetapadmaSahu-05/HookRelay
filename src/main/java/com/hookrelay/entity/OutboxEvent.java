package com.hookrelay.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "outbox_events",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "outbox_events_event_id_key",
            columnNames = {"event_id"}
        )
    }
)
public class OutboxEvent {

    public enum OutboxStatus {
        PENDING,
        PROCESSING,
        PUBLISHED,
        FAILED
    }

    @Id
    @Column(name = "outbox_id", nullable = false)
    private UUID outboxId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false, unique = true)
    private Event event;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private OutboxStatus status;

    @Column(name = "publish_attempts", nullable = false)
    private Integer publishAttempts;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "published_at")
    private OffsetDateTime publishedAt;

    protected OutboxEvent() {
    }

    public OutboxEvent(Event event) {
        this.outboxId = UUID.randomUUID();
        this.event = event;
        this.status = OutboxStatus.PENDING;
        this.publishAttempts = 0;
        this.createdAt = OffsetDateTime.now();
    }

    public UUID getOutboxId() {
        return outboxId;
    }

    public Event getEvent() {
        return event;
    }

    public OutboxStatus getStatus() {
        return status;
    }

    public Integer getPublishAttempts() {
        return publishAttempts;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getPublishedAt() {
        return publishedAt;
    }
}