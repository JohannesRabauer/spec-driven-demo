CREATE SEQUENCE meeting_template_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE meeting_template
(
    id          BIGINT                   DEFAULT nextval('meeting_template_seq') PRIMARY KEY,
    title       VARCHAR(100)             NOT NULL,
    description VARCHAR(500),
    created_by  BIGINT                   NOT NULL REFERENCES app_user (id),
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL
);
