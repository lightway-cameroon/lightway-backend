CREATE TABLE users (
    id UUID PRIMARY KEY,
    email VARCHAR(254) NOT NULL,
    name VARCHAR(120) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    suspension_reason VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    deleted_at TIMESTAMPTZ,
    CONSTRAINT users_email_key UNIQUE (email),
    CONSTRAINT users_role_chk CHECK (role IN ('CONDUCTEUR', 'ADMINISTRATEUR','SUPER_ADMINISTRATEUR')),
    CONSTRAINT users_status_chk CHECK (status IN ('ACTIF', 'SUSPENDU', 'SUPPRIME'))
);

CREATE UNIQUE INDEX users_email_lower_uidx ON users (lower(email));
CREATE INDEX users_status_created_idx ON users (status, created_at DESC);

CREATE TABLE consent_subjects (
    user_id UUID PRIMARY KEY REFERENCES users (id),
    role VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    CONSTRAINT consent_subjects_role_chk CHECK (role IN ('CONDUCTEUR', 'ADMINISTRATEUR','SUPER_ADMINISTRATEUR')),
    CONSTRAINT consent_subjects_status_chk CHECK (status IN ('ACTIF', 'SUSPENDU', 'SUPPRIME'))
);

CREATE TABLE consents (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users (id),
    purpose VARCHAR(64) NOT NULL,
    accepted BOOLEAN NOT NULL,
    text_version VARCHAR(64) NOT NULL,
    decided_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT consents_purpose_chk CHECK (purpose IN (
        'LOCALISATION_ARRIERE_PLAN',
        'STATISTIQUES_ANONYMES',
        'PARTAGE_SCORE_ENTREPRISE'
    ))
);

CREATE INDEX consents_user_purpose_decided_idx ON consents (user_id, purpose, decided_at DESC);

CREATE TABLE audit_logs (
    id UUID PRIMARY KEY,
    actor_id UUID,
    actor_role VARCHAR(32),
    action VARCHAR(64) NOT NULL,
    target_type VARCHAR(64) NOT NULL,
    target_id VARCHAR(64),
    details TEXT,
    ip_address VARCHAR(64),
    occurred_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX audit_logs_occurred_at_idx ON audit_logs (occurred_at DESC);
CREATE INDEX audit_logs_action_idx ON audit_logs (action);

CREATE TABLE processed_events (
    event_id UUID PRIMARY KEY,
    processed_at TIMESTAMPTZ NOT NULL
);
