CREATE TABLE client.player_blocks (
    blocker_id UUID NOT NULL REFERENCES client.client_users(id) ON DELETE CASCADE,
    blocked_id UUID NOT NULL REFERENCES client.client_users(id) ON DELETE CASCADE,
    created_on TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    PRIMARY KEY (blocker_id, blocked_id),
    CHECK (blocker_id <> blocked_id)
);

CREATE TABLE client.player_reports (
    id UUID PRIMARY KEY,
    reporter_id UUID NOT NULL REFERENCES client.client_users(id) ON DELETE CASCADE,
    reported_id UUID NOT NULL REFERENCES client.client_users(id) ON DELETE CASCADE,
    match_request_id UUID NOT NULL REFERENCES client.match_requests(id) ON DELETE CASCADE,
    reason VARCHAR(32) NOT NULL CHECK (reason IN ('HARASSMENT', 'SPAM_OR_SCAM', 'INAPPROPRIATE_CONTENT', 'OTHER')),
    details VARCHAR(500),
    post_snapshot JSONB,
    created_on TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    reviewed_on TIMESTAMP WITH TIME ZONE,
    UNIQUE (reporter_id, reported_id, match_request_id),
    CHECK (reporter_id <> reported_id)
);

CREATE INDEX player_reports_pending_idx ON client.player_reports (created_on)
    WHERE reviewed_on IS NULL;
