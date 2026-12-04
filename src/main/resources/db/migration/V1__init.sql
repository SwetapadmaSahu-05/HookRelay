-- USERS
CREATE TABLE users (
    user_id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- WEBHOOK ENDPOINTS
CREATE TABLE webhook_endpoints (
    endpoint_id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    url TEXT NOT NULL,
    signing_secret_encrypted TEXT NOT NULL,
    subscribed_event_types TEXT[] NOT NULL DEFAULT '{}',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'PAUSED', 'DISABLED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- INCOMING EVENTS
CREATE TABLE events (
    event_id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    event_type VARCHAR(150) NOT NULL,
    idempotency_key VARCHAR(255),
    payload JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_events_user_idempotency
        UNIQUE (user_id, idempotency_key)
);

-- EVENT DELIVERIES
CREATE TABLE deliveries (
    delivery_id UUID PRIMARY KEY,
    event_id UUID NOT NULL REFERENCES events(event_id) ON DELETE CASCADE,
    endpoint_id UUID NOT NULL REFERENCES webhook_endpoints(endpoint_id) ON DELETE CASCADE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'IN_PROGRESS', 'SUCCESS', 'FAILED')),
    retry_count INTEGER NOT NULL DEFAULT 0 CHECK (retry_count >= 0),
    max_retries INTEGER NOT NULL DEFAULT 5 CHECK (max_retries >= 0),
    next_attempt_at TIMESTAMPTZ,
    last_response_code INTEGER,
    last_error TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_delivery_event_endpoint UNIQUE (event_id, endpoint_id)
);

-- DELIVERY ATTEMPTS
CREATE TABLE delivery_attempts (
    attempt_id UUID PRIMARY KEY,
    delivery_id UUID NOT NULL REFERENCES deliveries(delivery_id) ON DELETE CASCADE,
    attempt_number INTEGER NOT NULL CHECK (attempt_number > 0),
    response_code INTEGER,
    response_body TEXT,
    error TEXT,
    started_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMPTZ,
    duration_ms BIGINT,
    CONSTRAINT uq_delivery_attempt_number UNIQUE (delivery_id, attempt_number)
);

-- OUTBOX EVENTS: RELIABLE RABBITMQ PUBLISHING
CREATE TABLE outbox_events (
    outbox_id UUID PRIMARY KEY,
    event_id UUID NOT NULL UNIQUE REFERENCES events(event_id) ON DELETE CASCADE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'PROCESSING', 'PUBLISHED', 'FAILED')),
    publish_attempts INTEGER NOT NULL DEFAULT 0 CHECK (publish_attempts >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at TIMESTAMPTZ
);

-- INDEXES
CREATE INDEX idx_webhook_endpoints_user
    ON webhook_endpoints(user_id);

CREATE INDEX idx_webhook_endpoints_status
    ON webhook_endpoints(status);

CREATE INDEX idx_events_user_created
    ON events(user_id, created_at DESC);

CREATE INDEX idx_events_type
    ON events(event_type);

CREATE INDEX idx_deliveries_status_next_attempt
    ON deliveries(status, next_attempt_at);

CREATE INDEX idx_deliveries_event
    ON deliveries(event_id);

CREATE INDEX idx_delivery_attempts_delivery
    ON delivery_attempts(delivery_id);

CREATE INDEX idx_outbox_status_created
    ON outbox_events(status, created_at);
