CREATE SEQUENCE note_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE note
(
    id             BIGINT                   DEFAULT nextval('note_seq') PRIMARY KEY,
    meeting_id     BIGINT                   NOT NULL REFERENCES meeting (id),
    author_id      BIGINT                   NOT NULL REFERENCES app_user (id),
    agenda_item_id BIGINT                   REFERENCES agenda_item (id),
    content        VARCHAR(2000)            NOT NULL,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL
);
