# Security

- Passwords use BCrypt.
- JWTs are signed HMAC tokens and expire after one hour by default.
- Protected APIs require a Bearer token.
- Service ownership is checked for CRUD operations.
- Heartbeat APIs require `X-Service-API-Key`.
- Service API keys are generated from 256 random bits, stored as SHA-256 digests, compared in constant time, and returned only at creation time. The high-entropy random key makes a fast digest suitable; user passwords remain BCrypt-hashed.
- Logout is intentionally stateless: the client removes the token. Revocation would require a server-side token/jti denylist.
- Secrets are environment variables or Kubernetes Secret references. The committed values are examples only.
- A historical GitHub secret-scanning alert was reported for `README.md` in commit `5864ea9`. The current Gitleaks run does not by itself establish whether that historical value was real, revoked, or the alert resolved; verify those points and revoke/rotate it if it was a real credential.
- Local credentials are generated once and retained on repeat initialization; Compose-published ports bind to loopback, and the Grafana admin password is generated rather than using a shared default.
- Trivy scans the filesystem and images; Syft emits CycloneDX JSON.
- Production secrets should be supplied by an external secret manager or sealed-secrets solution rather than committed plaintext.
- CI runs Gitleaks and fails Trivy filesystem/image scans for unfixed CRITICAL or HIGH findings. `npm audit --audit-level=high` is part of CI. The current audit reports no HIGH/CRITICAL npm issues, but does report moderate `glob` advisories in Karma's legacy test-runner dependency; pinning it to `glob` 15 breaks Karma's file discovery. Keep the high-severity gate explicit and revisit this dependency when migrating the test runner.
