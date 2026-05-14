CREATE SEQUENCE action_item_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE action_item
(
    id          BIGINT                   DEFAULT nextval('action_item_seq') PRIMARY KEY,
    meeting_id  BIGINT                   NOT NULL REFERENCES meeting (id),
    description VARCHAR(500)             NOT NULL,
    assignee_id BIGINT                   REFERENCES app_user (id),
    due_date    DATE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL
);
