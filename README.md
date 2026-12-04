# HookRelay

A reliable webhook delivery platform built using Java, Spring Boot, PostgreSQL, and RabbitMQ.

## Overview

HookRelay is a backend project designed to provide a reliable way for applications to send events to external webhook endpoints.

In modern applications, services often need to notify other systems when something happens, such as when an order is created, a payment is completed, or a user registers.

HookRelay aims to simplify this process by providing a centralized platform for receiving events, managing webhook subscriptions, and delivering event notifications reliably.

The system is designed around asynchronous processing, persistent event storage, retry handling, and secure webhook communication.

## Key Features

The following features represent the project scope and development roadmap:

- User and webhook endpoint management.
- Event ingestion and JSON payload storage.
- PostgreSQL-based persistent storage.
- Asynchronous event processing using RabbitMQ.
- Transactional Outbox Pattern for reliable message publishing.
- HMAC-SHA256 webhook request signing.
- Automatic delivery retries with exponential backoff.
- Dead Letter Queue (DLQ) for handling repeatedly failed deliveries.
- Idempotency to prevent duplicate event processing.
- Delivery attempt tracking and monitoring.
- Application health monitoring using Spring Boot Actuator.

**Development status:** The initial backend foundation, database schema, Flyway migration, Java entity and repository files, and GitHub setup are in place. The complete webhook delivery workflow is still under development. Individual features will be marked complete as they are implemented and tested.

## Architecture

The intended high-level architecture is:

```text
       External Application
              |
              | HTTP Request
              v
       +--------------+
       |  HookRelay   |
       | Spring Boot  |
       +--------------+
              |
              v
       +--------------+
       |  PostgreSQL  |
       | Event Storage|
       +--------------+
              |
              v
       +--------------+
       | Outbox Event |
       +--------------+
              |
              v
       +--------------+
       |  RabbitMQ    |
       | Message Queue|
       +--------------+
              |
              v
       +------------------+
       | Delivery Worker  |
       +------------------+
              |
              | HTTP POST
              | HMAC Signature
              v
       +------------------+
       | Customer Webhook |
       |    Endpoint      |
       +------------------+
```

The architecture separates event ingestion from webhook delivery so that event processing can happen asynchronously.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Primary programming language |
| Spring Boot 4.2.0 | Backend application framework |
| Spring Data JPA | Database access and ORM |
| Hibernate | Object-relational mapping |
| PostgreSQL 17 | Relational database |
| Flyway | Database schema migrations |
| RabbitMQ 4 | Asynchronous message processing |
| Maven | Dependency and build management |
| Docker | Containerization |
| Spring Boot Actuator | Application health monitoring |
| Jackson | JSON processing |
| Spring Validation | Request validation |
| Lombok | Reducing Java boilerplate |
| Testcontainers | Database integration testing |

## Database Design

HookRelay currently has a Flyway migration that creates six core database tables.

### 1. Users

Stores user information, including names, email addresses, and password hashes.

### 2. Webhook Endpoints

Stores webhook URLs registered by users, their subscribed event types, endpoint status, and encrypted signing-secret data.

### 3. Events

Stores incoming events, including event types, JSON payloads, idempotency keys, and creation timestamps.

### 4. Deliveries

Tracks delivery tasks associated with events and webhook endpoints. Stores delivery status, retry counts, and scheduling information.

### 5. Delivery Attempts

Maintains the history of individual delivery attempts, including response codes, errors, timestamps, and execution duration.

### 6. Outbox Events

Stores event-publishing records used as the foundation for implementing the Transactional Outbox Pattern.

### Database Relationships

- One user can register multiple webhook endpoints.
- One user can create multiple events.
- One event can have multiple delivery records.
- One webhook endpoint can receive multiple deliveries.
- One delivery can have multiple delivery attempts.
- An event can have one corresponding outbox record.

## Project Structure

```text
hookrelay/
|
|-- .mvn/
|-- src/
|   |-- main/
|   |   |-- java/com/hookrelay/
|   |   |   |-- entity/
|   |   |   |   |-- Delivery.java
|   |   |   |   |-- DeliveryAttempt.java
|   |   |   |   |-- Event.java
|   |   |   |   |-- OutboxEvent.java
|   |   |   |   |-- User.java
|   |   |   |   |-- WebhookEndpoint.java
|   |   |   |
|   |   |   |-- repository/
|   |   |   |   |-- DeliveryAttemptRepository.java
|   |   |   |   |-- DeliveryRepository.java
|   |   |   |   |-- EventRepository.java
|   |   |   |   |-- OutboxEventRepository.java
|   |   |   |   |-- UserRepository.java
|   |   |   |   |-- WebhookEndpointRepository.java
|   |   |   |
|   |   |   |-- HookrelayApplication.java
|   |   |
|   |   |-- resources/
|   |       |-- db/migration/
|   |       |   |-- V1__init.sql
|   |       |
|   |       |-- application.properties
|   |
|   |-- test/
|       |-- java/com/hookrelay/
|           |-- HookrelayApplicationTests.java
|
|-- .gitignore
|-- pom.xml
|-- mvnw
|-- mvnw.cmd
|-- README.md
```

## How It Works

The intended event delivery lifecycle is:

1. An external application registers a webhook endpoint with HookRelay.
2. The application sends an event to HookRelay through an API.
3. HookRelay validates and stores the incoming event in PostgreSQL.
4. Matching webhook endpoints are identified based on their event subscriptions.
5. Delivery records and an outbox event are created.
6. An outbox publisher sends pending delivery messages to RabbitMQ.
7. A delivery worker consumes messages from RabbitMQ.
8. The worker sends an HTTP POST request to the registered webhook endpoint.
9. The request includes an HMAC-SHA256 signature for verification.
10. Delivery results are stored in PostgreSQL.
11. Failed deliveries can be retried according to the retry policy.
12. Repeatedly failing deliveries can eventually be routed to a Dead Letter Queue.

This workflow is the intended system design; individual stages are being implemented incrementally.

## Reliability and Security Concepts

### Transactional Outbox Pattern

Helps prevent inconsistencies between database transactions and message publishing.

### Asynchronous Processing

RabbitMQ allows event delivery to happen independently of the initial event request.

### Retry Mechanism

Allows temporary delivery failures to be handled through scheduled retries and exponential backoff.

### Dead Letter Queue

Provides a way to isolate messages that cannot be successfully processed after the configured retry policy.

### Idempotency

Helps prevent duplicate processing when an event is received more than once.

### HMAC-SHA256

Provides a cryptographic signature that allows receiving applications to verify webhook authenticity and payload integrity.

## Getting Started

### Prerequisites

Install the following:

- Java 21 or later.
- Docker Desktop.
- Git.
- PostgreSQL 17.
- RabbitMQ 4.
- GitHub account (optional, for contributing).

### Clone the Repository

```bash
git clone https://github.com/SwetapadmaSahu-05/HookRelay.git
cd HookRelay
```

### Configure the Database

Create a PostgreSQL database named:

```text
hookrelay_db
```

Configure the database username and password using environment variables.

The application expects:

```text
Database URL: jdbc:postgresql://localhost:5432/hookrelay_db
Database User: hookrelay_user
Password Variable: HOOKRELAY_DB_PASSWORD
```

Set the password in PowerShell:

```powershell
$env:HOOKRELAY_DB_PASSWORD="your-local-database-password"
```

Never commit actual database passwords, API keys, or other secrets to GitHub.

### Run the Application

From the project root, execute:

```powershell
.\mvnw.cmd spring-boot:run
```

The application is configured to use port 8081.

### Health Check

After the application starts, visit:

```text
http://localhost:8081/actuator/health
```

This endpoint provides application health information.

Flyway uses the existing migration at:

```text
src/main/resources/db/migration/V1__init.sql
```

The migration has already been applied successfully to the development database.

## Development Roadmap

- [x] Initialize Java and Spring Boot project.
- [x] Configure PostgreSQL connectivity.
- [x] Add Flyway database migration support.
- [x] Create initial database schema.
- [x] Create initial entity classes.
- [x] Create initial repository interfaces.
- [x] Configure Actuator health monitoring.
- [x] Initialize Git and publish the repository on GitHub.
- [ ] Review and verify JPA entity mappings.
- [ ] Implement user management APIs.
- [ ] Implement webhook endpoint management APIs.
- [ ] Implement event ingestion APIs.
- [ ] Implement event validation and idempotency.
- [ ] Implement transactional outbox processing.
- [ ] Configure RabbitMQ exchanges and queues.
- [ ] Implement asynchronous delivery workers.
- [ ] Implement HMAC-SHA256 signing and verification.
- [ ] Implement retry handling and exponential backoff.
- [ ] Configure Dead Letter Queue processing.
- [ ] Implement delivery history and monitoring APIs.
- [ ] Add unit and integration tests.
- [ ] Improve security and production configuration.
- [ ] Complete documentation and deployment setup.

## Learning Objectives

This project is also intended to demonstrate practical understanding of:

- Java backend development.
- Spring Boot application architecture.
- RESTful API development.
- Relational database design.
- Asynchronous communication.
- Distributed-system reliability.
- Event-driven architecture.
- Secure service-to-service communication.
- Testing and deployment practices.

## Author

**Swetapadma Sahu**

GitHub: [SwetapadmaSahu-05](https://github.com/SwetapadmaSahu-05)

## License

This project is currently a personal learning and development project. A formal open-source license has not yet been added.
