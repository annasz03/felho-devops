# Observability

Spring Boot Actuator exposes health and Prometheus metrics. Prometheus scrapes the backend every 15 seconds. Grafana is provisioned with a Prometheus datasource and the ServiceOps dashboard. Logs are emitted as JSON with timestamp, severity, logger, message and a validated/generated `correlationId`; the filter echoes the ID in `X-Correlation-ID`.

Micrometer records HTTP request count, status and latency automatically. Service gauges report active, healthy, degraded and down counts; heartbeat processing and response-time timers, health-evaluation duration, active incidents and webhook delivery failures are also exposed.

## SLI/SLO

- API availability: `1 - (5xx responses / all HTTP responses)` over a 5-minute Prometheus rate; target 99.5%.
- API latency: p95 request duration from the HTTP latency histogram; target below 500 ms.
- Incident detection: missing-heartbeat event detected within two configured monitoring intervals.

Prometheus alert rules cover API availability, p95 latency and any service-down gauge. They evaluate and show firing state in Prometheus; an Alertmanager receiver/delivery route is not configured. These values come from observed Prometheus series, not seeded application counters. A new/local installation needs traffic and scrape time before rates are statistically useful; no baseline values are assumed.
