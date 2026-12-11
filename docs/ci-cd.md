# CI/CD

GitHub Actions runs backend verification, Angular unit tests and build, Kustomize rendering for all three overlays, Playwright journeys, Gitleaks, Trivy filesystem/image scans and Syft CycloneDX SBOM generation on pull requests and pushes to `main`. The E2E Compose job supplies non-production placeholder values for every required local credential, including Grafana's admin password, and allows the localhost and in-network frontend origins so it can run on a clean runner or in a browser container.

On successful pushes to `main` and version tags, the workflow publishes backend and frontend images to GHCR using the full commit SHA. On `main`, it also commits the image name/tag update to the development Kustomize overlay. Repository package permissions are granted only to the publishing job.

The Argo CD application manifests in `gitops/argocd/` separately synchronize the development and production overlays from `https://github.com/annasz03/felho-devops.git`. Development automatically reconciles the CI-updated SHA tag. Promotion to staging/production is a reviewed Git change to an immutable SHA tag. CI proves build quality; CD reconciles the Git desired state. The initial push has triggered GitHub Actions; the run result and any Argo CD sync remain unverified. Confirm GHCR package access before deploying to a cluster.
