# Architecture

ServiceOps is a modular monolith. Spring Boot owns authentication, service monitoring, incident lifecycle, persistence and integrations. Angular provides the operator UI. PostgreSQL is the system of record.

```mermaid
flowchart LR
  Browser -->|HTTPS| Angular
  Angular -->|REST / JWT| Spring[Spring Boot]
  Heartbeat[External application] -->|API key| Spring
  Spring --> PostgreSQL
  Spring -->|async HTTP POST| Webhook
  Spring -->|/actuator/prometheus| Prometheus
  Prometheus --> Grafana
```

## Backend
The backend uses controllers, DTOs, services, repositories and JPA entities. Scheduled health evaluation compares the latest heartbeat with each service interval and failure threshold, then opens or resolves incidents.

## Authentication
Registration hashes passwords with BCrypt. Login issues a signed JWT. Bearer requests are authenticated by `JwtFilter`; service heartbeats authenticate with a separate BCrypt-verified API key.
Browser origins are configured with `CORS_ALLOWED_ORIGINS` so the same API works behind the local Compose proxy and environment-specific Kubernetes ingress hosts.

## Incident lifecycle
An incident moves OPEN → ACKNOWLEDGED → RESOLVED. Recovery resolves the active incident and sends a webhook.
