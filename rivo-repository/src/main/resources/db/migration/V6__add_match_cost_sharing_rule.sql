ALTER TABLE client.match_requests
    ADD COLUMN cost_sharing_rule VARCHAR(20),
    ADD COLUMN cost_sharing_locked BOOLEAN NOT NULL DEFAULT FALSE,
    ADD CONSTRAINT ck_match_requests_cost_sharing_rule CHECK (
        cost_sharing_rule IS NULL
        OR cost_sharing_rule IN ('SPLIT_EVENLY', 'FREE')
        OR (cost_sharing_rule = 'LOSING_SIDE_PAYS' AND UPPER(BTRIM(request_type)) = 'OPPONENT')
    );

UPDATE client.match_requests request
SET cost_sharing_locked = TRUE
WHERE EXISTS (
    SELECT 1 FROM client.matches confirmed WHERE confirmed.match_request_id = request.id
);
