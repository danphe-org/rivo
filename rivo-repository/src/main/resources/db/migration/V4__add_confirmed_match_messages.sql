CREATE TABLE IF NOT EXISTS client.match_messages (
    id UUID PRIMARY KEY,
    match_id UUID NOT NULL REFERENCES client.matches(id) ON DELETE CASCADE,
    sender_id UUID NOT NULL REFERENCES client.client_users(id) ON DELETE CASCADE,
    receiver_id UUID NOT NULL REFERENCES client.client_users(id) ON DELETE CASCADE,
    content VARCHAR(2000) NOT NULL,
    created_on TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_match_message_content_nonblank CHECK (length(btrim(content)) > 0),
    CONSTRAINT ck_match_message_distinct_participants CHECK (sender_id <> receiver_id)
);

CREATE INDEX IF NOT EXISTS ix_match_messages_match_created
    ON client.match_messages (match_id, created_on DESC, id DESC);
