
package com.hookrelay;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hookrelay.entity.Event;
import com.hookrelay.entity.User;
import com.hookrelay.entity.WebhookEndpoint;
import com.hookrelay.repository.EventRepository;
import com.hookrelay.repository.UserRepository;
import com.hookrelay.repository.WebhookEndpointRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Testcontainers
@Transactional
class HookrelayApplicationTests {

    @Container
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17-alpine")
                    .withDatabaseName("hookrelay_test")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WebhookEndpointRepository webhookEndpointRepository;

    @Autowired
    private EventRepository eventRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private EntityManager entityManager;

    @Test
    void contextLoads() {
        // Confirms that the Spring application context starts successfully.
    }

    @Test
    void shouldPersistPostgresArrayAndJsonbMappings() throws Exception {

        // 1. Create and save a test user.
        User user = new User(
                "Test User",
                "test-" + UUID.randomUUID() + "@example.com",
                "test-password-hash"
        );

        userRepository.saveAndFlush(user);

        // 2. Create a webhook endpoint with PostgreSQL TEXT[] data.
        String[] subscribedEvents = {
                "order.created",
                "order.updated",
                "payment.completed"
        };

        WebhookEndpoint endpoint = new WebhookEndpoint(
                user,
                "https://example.com/webhooks",
                "test-encrypted-secret",
                subscribedEvents
        );

        webhookEndpointRepository.saveAndFlush(endpoint);

        // 3. Create an event with a JSON payload for PostgreSQL JSONB.
        JsonNode payload = objectMapper.readTree(
                """
                {
                    "orderId": "order-123",
                    "event": "order.created",
                    "amount": 1499
                }
                """
        );

        Event event = new Event(
                user,
                "order.created",
                "test-idempotency-key",
                payload
        );

        eventRepository.saveAndFlush(event);

        // 4. Clear Hibernate's first-level cache.
        // This ensures we read the data back from PostgreSQL.
        entityManager.clear();

        // 5. Reload the webhook endpoint and verify TEXT[] mapping.
        WebhookEndpoint savedEndpoint =
                webhookEndpointRepository.findById(endpoint.getEndpointId())
                        .orElseThrow();

        assertArrayEquals(
                subscribedEvents,
                savedEndpoint.getSubscribedEventTypes()
        );

        // 6. Reload the event and verify JSONB mapping.
        Event savedEvent =
                eventRepository.findById(event.getEventId())
                        .orElseThrow();

        assertNotNull(savedEvent.getPayload());

        assertEquals(
                "order-123",
                savedEvent.getPayload().get("orderId").asText()
        );

        assertEquals(
                "order.created",
                savedEvent.getPayload().get("event").asText()
        );

        assertEquals(
                1499,
                savedEvent.getPayload().get("amount").asInt()
        );
    }
}
