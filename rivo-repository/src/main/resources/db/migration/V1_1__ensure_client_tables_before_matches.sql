CREATE SCHEMA IF NOT EXISTS client;

CREATE TABLE IF NOT EXISTS client.client_users (
    id               UUID PRIMARY KEY,
    name             VARCHAR(100) NOT NULL,
    email            VARCHAR(255) NOT NULL UNIQUE,
    password         VARCHAR(255),
    phone            VARCHAR(30),
    created_by       VARCHAR(36),
    created_on       TIMESTAMP WITH TIME ZONE NOT NULL,
    last_modified_by VARCHAR(36),
    last_modified_on TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_by       VARCHAR(36),
    deleted_on       TIMESTAMP WITH TIME ZONE,
    active           BOOLEAN NOT NULL DEFAULT TRUE,
    deleted          BOOLEAN NOT NULL DEFAULT FALSE,
    remark           TEXT,
    version          BIGINT NOT NULL DEFAULT 1,
    verified         BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX IF NOT EXISTS ix_client_users_email ON client.client_users(email);

CREATE TABLE IF NOT EXISTS client.user_roles (
    id               UUID PRIMARY KEY,
    user_id          UUID NOT NULL REFERENCES client.client_users(id) ON DELETE CASCADE,
    role             VARCHAR(50) NOT NULL DEFAULT 'CLIENT',
    created_by       VARCHAR(36),
    created_on       TIMESTAMP WITH TIME ZONE NOT NULL,
    last_modified_by VARCHAR(36),
    last_modified_on TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_by       VARCHAR(36),
    deleted_on       TIMESTAMP WITH TIME ZONE,
    active           BOOLEAN NOT NULL DEFAULT TRUE,
    deleted          BOOLEAN NOT NULL DEFAULT FALSE,
    remark           TEXT,
    version          BIGINT NOT NULL DEFAULT 1
);

CREATE INDEX IF NOT EXISTS ix_client_user_roles_user_id ON client.user_roles(user_id);
CREATE INDEX IF NOT EXISTS ix_client_user_roles_role ON client.user_roles(role);

CREATE TABLE IF NOT EXISTS client.client_otps (
    id                  UUID PRIMARY KEY,
    identifier          VARCHAR(255) NOT NULL,
    otp_hash            VARCHAR(255) NOT NULL,
    purpose             VARCHAR(50) NOT NULL DEFAULT 'REGISTRATION',
    attempts            INT NOT NULL DEFAULT 0,
    max_attempts        INT NOT NULL DEFAULT 5,
    resend_available_at TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    consumed            BOOLEAN NOT NULL DEFAULT FALSE,
    consumed_at         TIMESTAMP WITH TIME ZONE,
    created_by          VARCHAR(36),
    created_on          TIMESTAMP WITH TIME ZONE NOT NULL,
    last_modified_by    VARCHAR(36),
    last_modified_on    TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_by          VARCHAR(36),
    deleted_on          TIMESTAMP WITH TIME ZONE,
    active              BOOLEAN NOT NULL DEFAULT TRUE,
    deleted             BOOLEAN NOT NULL DEFAULT FALSE,
    remark              TEXT,
    version             BIGINT NOT NULL DEFAULT 1
);

CREATE INDEX IF NOT EXISTS ix_client_otps_identifier ON client.client_otps(identifier);
CREATE INDEX IF NOT EXISTS ix_client_otps_purpose ON client.client_otps(purpose);
CREATE INDEX IF NOT EXISTS ix_client_otps_expires_at ON client.client_otps(expires_at);

CREATE TABLE IF NOT EXISTS client.match_requests (
    id               UUID PRIMARY KEY,
    requested_by     UUID NOT NULL REFERENCES client.client_users(id) ON DELETE CASCADE,
    request_type     VARCHAR(50) NOT NULL,
    status           VARCHAR(50) NOT NULL DEFAULT 'OPEN',
    game             VARCHAR(100) NOT NULL,
    category         VARCHAR(100),
    message          TEXT,
    time             TIMESTAMP,
    urgent           BOOLEAN NOT NULL DEFAULT FALSE,
    created_by       VARCHAR(36),
    created_on       TIMESTAMP WITH TIME ZONE NOT NULL,
    last_modified_by VARCHAR(36),
    last_modified_on TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_by       VARCHAR(36),
    deleted_on       TIMESTAMP WITH TIME ZONE,
    active           BOOLEAN NOT NULL DEFAULT TRUE,
    deleted          BOOLEAN NOT NULL DEFAULT FALSE,
    remark           TEXT,
    version          BIGINT NOT NULL DEFAULT 1,
    location         VARCHAR(255),
    players_needed   INT
);

CREATE INDEX IF NOT EXISTS ix_match_requests_requested_by ON client.match_requests(requested_by);
CREATE INDEX IF NOT EXISTS ix_match_requests_request_type ON client.match_requests(request_type);
CREATE INDEX IF NOT EXISTS ix_match_requests_status ON client.match_requests(status);
CREATE INDEX IF NOT EXISTS ix_match_requests_game ON client.match_requests(game);
CREATE INDEX IF NOT EXISTS ix_match_requests_category ON client.match_requests(category);
CREATE INDEX IF NOT EXISTS ix_match_requests_location ON client.match_requests(location);
CREATE INDEX IF NOT EXISTS ix_match_requests_created_on ON client.match_requests(created_on DESC);
