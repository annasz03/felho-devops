# Disaster Recovery

Database backup uses `pg_dump -Fc` to create a binary-safe custom-format dump copied from the database container. Restore uses `pg_restore --clean --if-exists`; the local script retains the newest 14 days of matching dumps.

Run `scripts/test-recovery.ps1` to exercise the scripts. It starts a uniquely named Compose project with its own PostgreSQL volume, lets the backend apply the schema, stops the backend, inserts a unique user marker, backs up the database, deletes the marker (simulated data loss), restores the dump and checks the marker is present again. The test removes its own volume and temporary dump on exit; it never restores into the normal development database.

Recovery execution result: **passed** in an isolated Compose project. The marker was deleted and recovered from a PostgreSQL custom-format dump; the temporary database volume and dump were removed afterward. The ordinary Compose database and its persistent volume were not modified.

For Kubernetes rollback, use `kubectl rollout undo deployment/backend -n serviceops-production` and `kubectl rollout undo deployment/frontend -n serviceops-production`. A live cluster rollback has not been run from this local workspace. Database migrations must remain backward compatible for at least one application version; the current V1 migration has no reverse migration.
