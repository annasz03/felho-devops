# User Journeys

## 1: Register and create a service
Precondition: frontend and backend are running.
1. Register a user and sign in.
2. Open Services and submit a valid service.
Expected: the service appears on the dashboard and the one-time API key is returned.
Failure case: invalid registration data is rejected with a validation response.
Automated: `e2e/tests/journeys.spec.ts` (Playwright).

## 2: Heartbeat, incident and recovery
Precondition: a service and API key exist.
1. Stop submitting heartbeats beyond the configured threshold.
2. Wait for the scheduled evaluator.
3. Submit a healthy heartbeat.
Expected: one OPEN incident is created; a valid heartbeat immediately marks the service HEALTHY and resolves the incident.
Failure cases: wrong API keys receive 401; subsequent evaluations do not create duplicate active incidents.
Automated: `backend/src/test/java/dev/serviceops/scheduled/HealthEvaluationSchedulerTest.java`, `backend/src/test/java/dev/serviceops/service/ServiceManagerTest.java`, and the Playwright recovery case.

## 3: Unauthorized retry
1. Send a heartbeat with an incorrect service key.
2. Receive 401.
3. Retry using the service's valid key.
Expected: the rejected request has no heartbeat side effects; the valid request returns 202.
Automated: `e2e/tests/journeys.spec.ts`.
