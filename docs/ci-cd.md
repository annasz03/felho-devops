# CI/CD

GitHub Actions runs backend verification, Angular unit tests and build, Playwright journeys, Gitleaks, Trivy filesystem/image scans and Syft CycloneDX SBOM generation on pull requests and pushes to `main`.

On successful pushes to `main` and version tags, the workflow publishes backend and frontend images to GHCR using the full commit SHA. On `main`, it also commits the image name/tag update to the development Kustomize overlay. Repository package permissions are granted only to the publishing job.

Argo CD synchronizes `kubernetes/overlays/production`. Promotion to staging/production is a reviewed Git change to an immutable SHA tag. CI proves build quality; CD reconciles the reviewed Git desired state. The repository URL and GHCR package permissions must be configured for the actual GitHub repository before this workflow can publish or Argo CD can sync.
