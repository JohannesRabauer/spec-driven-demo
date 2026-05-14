CREATE SEQUENCE meeting_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE meeting
(
    id           BIGINT                   DEFAULT nextval('meeting_seq') PRIMARY KEY,
    title        VARCHAR(100)             NOT NULL,
    template_id  BIGINT                   REFERENCES meeting_template (id),
    organizer_id BIGINT                   NOT NULL REFERENCES app_user (id),
    scheduled_at TIMESTAMP WITH TIME ZONE NOT NULL,
    location     VARCHAR(200),
    status       VARCHAR(20)              NOT NULL CHECK (status IN ('DRAFT', 'SCHEDULED', 'LIVE', 'COMPLETED', 'CANCELLED')),
    public_token VARCHAR(64)
);
