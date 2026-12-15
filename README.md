# Junction – Multi-Tenant API Gateway

A distributed, event-driven API Gateway built using Java and Spring Boot, designed to provide centralized API management, dynamic request routing, tenant isolation, and gateway analytics.

## Architecture

Junction consists of three independent Spring Boot microservices:

### 1. API Management Service
Responsible for organization management, tenant administration, and centralized API route configuration.

- Organization registration and management.
- Tenant administrator provisioning.
- API route registration, modification, activation, and deactivation.
- Route-level configuration and validation.
- Organization-scoped resource management.
- Administrative auditing.

### 2. Smart Gateway Service
Responsible for handling incoming API traffic and forwarding requests to their configured downstream services.

- Dynamic API routing and reverse proxying.
- In-memory route configuration management.
- JWT-based authentication and route-level authorization.
- Request path and header transformations.
- Configurable route-level timeouts.
- Request filters and interceptors.
- Correlation ID propagation.
- Asynchronous access-event publishing using Kafka.

### 3. Analytics Service
Responsible for consuming gateway access events and exposing analytics endpoints.

- Kafka event consumption.
- Gateway access-event processing.
- Analytics event persistence using MongoDB.
- REST endpoints for retrieving gateway analytics.

## Technology Stack

| Category | Technology |
|---|---|
| Language | Java |
| Framework | Spring Boot |
| Security | Spring Security, JWT |
| ORM | Spring Data JPA, Hibernate |
| Relational Database | MySQL |
| Document Database | MongoDB |
| Database Migrations | Flyway |
| Event Streaming | Apache Kafka |
| Build Tool | Maven |
| Architecture | Microservices, Event-Driven Architecture |

## Core Features

**Multi-Tenancy and Access Control**
- Organization-level resource isolation.
- Role-based access control.
- JWT authentication and authorization.
- Three application roles: PLATFORM_ADMIN, TENANT_ADMIN, GATEWAY_SERVICE.

**Dynamic Routing**
- Centrally managed API routes.
- Dynamic route resolution.
- Reverse proxying to downstream services.
- Configurable path and header transformations.
- Route-level timeout handling.

**Event-Driven Communication**
- Kafka-based asynchronous communication.
- Gateway access-event publishing.
- Independent analytics event processing.
- Separation of synchronous request processing and background workloads.

**Database Management**
- MySQL for structured organization and route configuration data.
- MongoDB for flexible analytics event storage.
- Flyway for version-controlled database schema migrations.
- JPA and Hibernate for relational persistence.

**Application-Level Engineering**
- Global exception handling.
- Request DTO validation.
- Correlation ID propagation.
- Filters and interceptors.
- AOP-based administrative auditing.

## High-Level Architecture

```text
                 API Consumers
                       |
                       v
             Smart Gateway Service
                       |
                Route Resolution
                       |
                Request Processing
                       |
                       v
               Downstream APIs
                       |
                       v
                Kafka Events
                       |
                       v
               Analytics Service
                       |
                       v
                   MongoDB


              API Management Service
                       |
                 MySQL Database
                       |
              Route Configurations
                       |
                       v
              Smart Gateway Service
```

## Project Documentation

The system design is documented separately using Excalidraw, covering:

- System architecture and service interactions.
- Sequence diagrams.
- Database schema and entity relationships.
- JWT claims and security architecture.
- REST controller endpoints and custom operations.
- Request validation and configuration rules.

## Current Development Status

Core microservice architecture, API management, security, dynamic routing, and Kafka integration are under development.

**Planned Enhancements**
- Redis-based distributed rate limiting.
- Redis-backed idempotency checks for POST requests.
- Kafka retry mechanisms and dead-letter topics.
- Automated unit and integration testing.
- Performance benchmarking and load testing.
- Containerized deployment using Docker Compose.

---

**Junction** – Built with Java, Spring Boot, and Apache Kafka.