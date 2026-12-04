package com.hookrelay.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "delivery_attempts",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_delivery_attempt_number",
            columnNames = {"delivery_id", "attempt_number"}
        )
    }
)
public class DeliveryAttempt {

    @Id
    @Column(name = "attempt_id", nullable = false)
    private UUID attemptId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_id", nullable = false)
    private Delivery delivery;

    @Column(name = "attempt_number", nullable = false)
    private Integer attemptNumber;

    @Column(name = "response_code")
    private Integer responseCode;

    @Column(name = "response_body", columnDefinition = "TEXT")
    private String responseBody;

    @Column(name = "error", columnDefinition = "TEXT")
    private String error;

    @Column(name = "started_at", nullable = false, updatable = false)
    private OffsetDateTime startedAt;

    @Column(name = "completed_at")
    private OffsetDateTime completedAt;

    @Column(name = "duration_ms")
    private Long durationMs;

    protected DeliveryAttempt() {
    }

    public DeliveryAttempt(Delivery delivery, Integer attemptNumber) {
        this.attemptId = UUID.randomUUID();
        this.delivery = delivery;
        this.attemptNumber = attemptNumber;
        this.startedAt = OffsetDateTime.now();
    }

    public UUID getAttemptId() {
        return attemptId;
    }

    public Delivery getDelivery() {
        return delivery;
    }

    public Integer getAttemptNumber() {
        return attemptNumber;
    }

    public Integer getResponseCode() {
        return responseCode;
    }

    public String getResponseBody() {
        return responseBody;
    }

    public String getError() {
        return error;
    }

    public OffsetDateTime getStartedAt() {
        return startedAt;
    }

    public OffsetDateTime getCompletedAt() {
        return completedAt;
    }

    public Long getDurationMs() {
        return durationMs;
    }
}