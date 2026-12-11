ALTER TABLE client.client_users
    ADD COLUMN credential_version BIGINT NOT NULL DEFAULT 0;
