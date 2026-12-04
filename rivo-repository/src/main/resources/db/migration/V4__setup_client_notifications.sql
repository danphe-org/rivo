CREATE TABLE client.notification_history (
    id               UUID PRIMARY KEY,
    client_user_id   UUID REFERENCES client.client_users(id) ON DELETE SET NULL,
    title            VARCHAR(500) NOT NULL,
    body             TEXT,
    status           VARCHAR(10) NOT NULL DEFAULT 'UNREAD' CHECK (status IN ('UNREAD', 'READ')),
    reference_id     UUID,
    reference_type   VARCHAR(50),
    metadata         JSONB,
    active           BOOLEAN NOT NULL DEFAULT TRUE,
    created_by       VARCHAR(36),
    created_on       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    last_modified_by VARCHAR(36),
    last_modified_on TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    deleted_by       VARCHAR(36),
    deleted_on       TIMESTAMP WITH TIME ZONE,
    deleted          BOOLEAN NOT NULL DEFAULT FALSE,
    remark           TEXT,
    version          BIGINT NOT NULL DEFAULT 1
);

CREATE INDEX ix_notification_history_client_user_id
    ON client.notification_history (client_user_id);
