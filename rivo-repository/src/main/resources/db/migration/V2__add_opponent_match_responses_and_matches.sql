CREATE TABLE client.match_request_responses (
    id                UUID PRIMARY KEY,
    match_request_id  UUID NOT NULL REFERENCES client.match_requests(id) ON DELETE CASCADE,
    responder_id      UUID NOT NULL REFERENCES client.client_users(id) ON DELETE CASCADE,
    created_by        VARCHAR(36),
    created_on        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    last_modified_by  VARCHAR(36),
    last_modified_on  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    deleted_by        VARCHAR(36),
    deleted_on        TIMESTAMP WITH TIME ZONE,
    active            BOOLEAN NOT NULL DEFAULT TRUE,
    deleted           BOOLEAN NOT NULL DEFAULT FALSE,
    remark            TEXT,
    version           BIGINT NOT NULL DEFAULT 1,
    UNIQUE (match_request_id, responder_id),
    UNIQUE (match_request_id, responder_id, id)
);

CREATE INDEX ix_match_request_responses_request_created
    ON client.match_request_responses (match_request_id, created_on DESC, id DESC);

CREATE TABLE client.matches (
    id                    UUID PRIMARY KEY,
    match_request_id      UUID NOT NULL UNIQUE REFERENCES client.match_requests(id) ON DELETE CASCADE,
    accepted_response_id  UUID NOT NULL,
    requester_id          UUID NOT NULL REFERENCES client.client_users(id) ON DELETE CASCADE,
    opponent_id           UUID NOT NULL REFERENCES client.client_users(id) ON DELETE CASCADE,
    created_by            VARCHAR(36),
    created_on            TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    last_modified_by      VARCHAR(36),
    last_modified_on      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    deleted_by            VARCHAR(36),
    deleted_on            TIMESTAMP WITH TIME ZONE,
    active                BOOLEAN NOT NULL DEFAULT TRUE,
    deleted               BOOLEAN NOT NULL DEFAULT FALSE,
    remark                TEXT,
    version               BIGINT NOT NULL DEFAULT 1,
    CHECK (requester_id <> opponent_id),
    FOREIGN KEY (match_request_id, opponent_id, accepted_response_id)
        REFERENCES client.match_request_responses(match_request_id, responder_id, id) ON DELETE CASCADE
);
