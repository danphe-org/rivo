ALTER TABLE client.match_messages
    ADD CONSTRAINT ck_match_message_content_max_100
    CHECK (char_length(content) <= 100) NOT VALID;
