# Architecture Decisions

## ADR-001: Spring Boot
- Decision: Java 21 and Spring Boot 4.0.10.
- Reason: mature modular monolith, JPA, Security, scheduling and Actuator support.
- Alternatives: Micronaut/Quarkus; rejected for lower familiarity and ecosystem overhead.

## ADR-002: Angular
- Decision: Angular 22 with standalone components and functional interceptors.
- Reason: strong routing, forms and enterprise TypeScript support.
- Trade-off: larger build tooling than React.

## ADR-003: PostgreSQL
- Decision: PostgreSQL and Flyway.
- Reason: durable relational transactions and migrations.
- Alternative: H2 for tests only.

## ADR-004: Docker Compose
- Decision: Compose for local reproducibility.
- Reason: one-command database, application and observability startup.

## ADR-005: Kubernetes and Kustomize
- Decision: declarative Kustomize overlays.
- Reason: environment separation without a cloud dependency.

## ADR-006: GitOps
- Decision: Argo CD for production desired state.
- Limitation: a cluster is not provisioned or continuously operated by this repository.

## ADR-007: Prometheus and Grafana
- Decision: Micrometer metrics, Prometheus scraping and Grafana dashboards.
- Reason: local, vendor-neutral observability.

## ADR-008: Serialize scheduled health evaluation
- Decision: lock monitored-service rows while evaluating health in a database transaction.
- Reason: Kubernetes runs multiple backend replicas; a database row lock prevents competing scheduler instances from opening duplicate active incidents for the same service.
- Trade-off: evaluations wait on each other and heartbeats may briefly wait for the corresponding service row. The current scale and evaluation work are small enough for this simple coordination mechanism.
