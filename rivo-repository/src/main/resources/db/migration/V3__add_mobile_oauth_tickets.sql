CREATE TABLE client.mobile_oauth_tickets (
    token_hash VARCHAR(64) PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES client.client_users(id) ON DELETE CASCADE,
    code_challenge VARCHAR(43) NOT NULL,
    expires_at_epoch_ms BIGINT NOT NULL
);

CREATE INDEX ix_mobile_oauth_tickets_expiry
    ON client.mobile_oauth_tickets(expires_at_epoch_ms);
