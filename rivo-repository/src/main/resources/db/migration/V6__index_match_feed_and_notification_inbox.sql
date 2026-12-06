CREATE INDEX ix_match_requests_live_scheduled_time
    ON client.match_requests ("time")
    WHERE deleted = FALSE;

CREATE INDEX ix_notification_history_recipient_created
    ON client.notification_history (client_user_id, created_on DESC, id DESC)
    WHERE active AND NOT deleted;

CREATE INDEX ix_notification_history_recipient_unread
    ON client.notification_history (client_user_id, created_on DESC, id DESC)
    WHERE active AND NOT deleted AND status = 'UNREAD';
