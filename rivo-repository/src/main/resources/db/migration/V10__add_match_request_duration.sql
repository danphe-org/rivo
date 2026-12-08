ALTER TABLE client.match_requests
    ADD COLUMN duration_minutes INTEGER,
    ADD CONSTRAINT ck_match_request_duration
        CHECK (duration_minutes IS NULL OR ("time" IS NOT NULL AND duration_minutes BETWEEN 1 AND 1440));
