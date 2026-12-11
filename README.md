# ServiceOps

ServiceOps is an individually maintainable service-monitoring and incident-management system. It stores users, services, heartbeats, and incidents in PostgreSQL; evaluates missing heartbeats in the backend; and exposes the results through an Angular dashboard and Prometheus metrics.

The project is intended as a one-person university assignment. It uses a modular monolith rather than microservices so its monitoring, security, persistence, release, and recovery practices remain reproducible on a developer workstation.

## Features

- BCrypt account passwords, signed JWT login, protected APIs, owner-scoped services/incidents, and per-service heartbeat keys.
- Heartbeat persistence, scheduled health evaluation, duplicate incident prevention, and recovery resolution.
- Incident acknowledgement, comments, and asynchronous webhook notifications with bounded request timeouts and retry attempts.
- Angular registration, login, dashboard, service entry, incident status, and settings views.
- PostgreSQL/Flyway, Docker Compose, Prometheus/Grafana, GitHub Actions, Kustomize overlays, and Argo CD definition.

## Start locally

Prerequisites: Docker Desktop/Engine with Compose, Windows PowerShell, and (for local tests) Java 21/Maven, Node 24/npm, and Chromium.

```powershell
Copy-Item .env.example .env
powershell.exe -ExecutionPolicy Bypass -NoProfile -File .\scripts\init-local-env.ps1
docker compose up --build --wait
```

The credential-generation script fills missing/example values in `.env` with random local-only values; rerunning it preserves existing credentials. `.env` is ignored by Git. Never reuse these values outside a local development environment. For a custom UI host, set `CORS_ALLOWED_ORIGINS` to a comma-separated list of trusted browser origins.

| Component | Address |
|---|---|
| Angular UI | http://localhost:4200 |
| Backend API | http://localhost:8080/api/v1 |
| Actuator health | http://localhost:8080/actuator/health |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 (username `admin`; password is in `.env`) |

Compose publishes local services only on loopback. Register through the UI. Create a monitored service and retain the one-time API key shown on creation. Send a heartbeat:

```powershell
curl.exe -X POST http://localhost:8080/api/v1/heartbeats/SERVICE_ID `
  -H "X-Service-API-Key: SERVICE_API_KEY" `
  -H "Content-Type: application/json" `
  --data-binary '{"status":"UP","responseTimeMs":35}'
```

For cleanup, use `docker compose down`; it preserves the PostgreSQL named volume. `docker compose down -v` deletes local database state.

## Tests and checks

```powershell
cd backend
mvn verify

cd ..\frontend
npm ci
npm test
npm run build

cd ..\e2e
npm ci
npx playwright install chromium
npm test
```

The E2E Playwright configuration starts Compose with a short evaluation interval outside CI. The three journeys cover account/service registration, unauthorized and accepted heartbeat calls, and missed-heartbeat incident recovery.

## Kubernetes / GitOps

Build and deploy locally to a pre-created Kind cluster:

```powershell
Copy-Item .env.example .env
powershell.exe -ExecutionPolicy Bypass -NoProfile -File .\scripts\init-local-env.ps1
powershell.exe -ExecutionPolicy Bypass -NoProfile -File .\scripts\deploy-kind.ps1
kubectl port-forward service/frontend 4200:80 -n serviceops-development
```

The script builds and loads local images, creates a namespace-local Kubernetes Secret from `.env`, applies the development Kustomize overlay, then waits for both rollouts. Staging and production overlays use separate namespaces and ingress hosts (`serviceops-staging.local`, `serviceops.local`); development accepts the documented localhost port-forward and `serviceops-development.local`. Change image tags to an immutable commit SHA before promotion; use `kubectl rollout undo deployment/backend -n serviceops-production` and the matching frontend command for rollback.

`gitops/argocd/serviceops.yaml` must be configured with the actual Git repository URL and Argo CD installed. The CI workflow publishes SHA-tagged images on pushes to `main` and updates the development overlay in Git. Staging/production promotion remains a reviewed Git change. No cluster or GHCR deployment is claimed as run by this repository checkout.

## Backup and restore

With the Compose database running:

```powershell
powershell.exe -ExecutionPolicy Bypass -NoProfile -File .\scripts\backup-db.ps1
powershell.exe -ExecutionPolicy Bypass -NoProfile -File .\scripts\restore-db.ps1 -File .\backups\serviceops-YYYYMMDD-HHMMSS.dump
powershell.exe -ExecutionPolicy Bypass -NoProfile -File .\scripts\test-recovery.ps1
```

Backups use PostgreSQL custom format (binary-safe), with a 14-day local retention default. `test-recovery.ps1` creates a uniquely named, isolated Compose project and volume, starts the backend to initialize the schema, then inserts a marker, backs up, deletes the marker, restores, verifies it, and removes only that temporary environment. It does not touch the normal Compose database. See [docs/disaster-recovery.md](docs/disaster-recovery.md) for results and limitations.

## Architecture and evidence

- Architecture and decisions: [docs/architecture.md](docs/architecture.md), [docs/architecture-decisions.md](docs/architecture-decisions.md)
- Security and observability: [docs/security.md](docs/security.md), [docs/observability.md](docs/observability.md)
- CI/CD and recovery: [docs/ci-cd.md](docs/ci-cd.md), [docs/disaster-recovery.md](docs/disaster-recovery.md)
- User journeys and AI disclosure: [docs/user-journeys.md](docs/user-journeys.md), [docs/ai-usage.md](docs/ai-usage.md)
- Requirement-by-requirement evidence: [docs/grading-matrix.md](docs/grading-matrix.md)

The matrix separates implemented capabilities from checks actually run. A local manifest render or Docker build is not evidence that a remote GitHub Actions workflow or Argo CD sync has run.

## Troubleshooting

- If Compose reports missing credentials, run `scripts/init-local-env.ps1` after copying `.env.example`.
- If a port is occupied, change the relevant port in `.env`.
- If the backend does not become healthy, inspect `docker compose logs backend postgres`.
- To start clean without removing containers manually, run `docker compose down`; only use `-v` when you intend to delete local data.
