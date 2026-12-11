CREATE TABLE users (
 id BIGSERIAL PRIMARY KEY,
 email VARCHAR(255) NOT NULL UNIQUE,
 password_hash VARCHAR(255) NOT NULL,
 role VARCHAR(32) NOT NULL,
 display_name VARCHAR(120),
 created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE monitored_services (
 id BIGSERIAL PRIMARY KEY,
 owner_id BIGINT NOT NULL REFERENCES users(id),
 name VARCHAR(120) NOT NULL,
 description VARCHAR(1000),
 endpoint_url VARCHAR(2048) NOT NULL,
 monitoring_interval_ms BIGINT NOT NULL,
 failure_threshold INTEGER NOT NULL,
 status VARCHAR(32) NOT NULL,
 api_key_hash VARCHAR(255) NOT NULL,
 created_at TIMESTAMP NOT NULL,
 last_heartbeat_at TIMESTAMP,
 last_success_at TIMESTAMP
);

CREATE TABLE heartbeats (
 id BIGSERIAL PRIMARY KEY,
 service_id BIGINT NOT NULL REFERENCES monitored_services(id) ON DELETE CASCADE,
 received_at TIMESTAMP NOT NULL,
 status VARCHAR(32) NOT NULL,
 response_time_ms BIGINT,
 metadata VARCHAR(4000)
);

CREATE TABLE incidents (
 id BIGSERIAL PRIMARY KEY,
 service_id BIGINT NOT NULL REFERENCES monitored_services(id) ON DELETE CASCADE,
 title VARCHAR(200) NOT NULL,
 description VARCHAR(2000),
 severity VARCHAR(32) NOT NULL,
 status VARCHAR(32) NOT NULL,
 opened_at TIMESTAMP NOT NULL,
 resolved_at TIMESTAMP,
 acknowledged_at TIMESTAMP
);

CREATE TABLE incident_comments (
 id BIGSERIAL PRIMARY KEY,
 incident_id BIGINT NOT NULL REFERENCES incidents(id) ON DELETE CASCADE,
 author_id BIGINT NOT NULL REFERENCES users(id),
 body VARCHAR(2000) NOT NULL,
 created_at TIMESTAMP NOT NULL
);

CREATE TABLE audit_logs (
 id BIGSERIAL PRIMARY KEY,
 actor_id BIGINT,
 action VARCHAR(100) NOT NULL,
 entity_type VARCHAR(100) NOT NULL,
 entity_id VARCHAR(100),
 details VARCHAR(4000),
 created_at TIMESTAMP NOT NULL
);
