package com.hookrelay.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "webhook_endpoints")
public class WebhookEndpoint {

    public enum EndpointStatus {
        ACTIVE,
        PAUSED,
        DISABLED
    }

    @Id
    @Column(name = "endpoint_id", nullable = false)
    private UUID endpointId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "url", nullable = false, columnDefinition = "TEXT")
    private String url;

    @Column(
        name = "signing_secret_encrypted",
        nullable = false,
        columnDefinition = "TEXT"
    )
    private String signingSecretEncrypted;

    @Column(
        name = "subscribed_event_types",
        nullable = false,
        columnDefinition = "TEXT[]"
    )
    private String[] subscribedEventTypes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EndpointStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected WebhookEndpoint() {
    }

    public WebhookEndpoint(
            User user,
            String url,
            String signingSecretEncrypted,
            String[] subscribedEventTypes) {

        this.endpointId = UUID.randomUUID();
        this.user = user;
        this.url = url;
        this.signingSecretEncrypted = signingSecretEncrypted;
        this.subscribedEventTypes = subscribedEventTypes;
        this.status = EndpointStatus.ACTIVE;

        this.createdAt = OffsetDateTime.now();
        this.updatedAt = OffsetDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    public UUID getEndpointId() {
        return endpointId;
    }

    public User getUser() {
        return user;
    }

    public String getUrl() {
        return url;
    }

    public String getSigningSecretEncrypted() {
        return signingSecretEncrypted;
    }

    public String[] getSubscribedEventTypes() {
        return subscribedEventTypes;
    }

    public EndpointStatus getStatus() {
        return status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}