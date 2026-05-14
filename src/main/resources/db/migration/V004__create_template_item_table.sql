CREATE SEQUENCE template_item_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE template_item
(
    id                 BIGINT       DEFAULT nextval('template_item_seq') PRIMARY KEY,
    template_id        BIGINT       NOT NULL REFERENCES meeting_template (id),
    title              VARCHAR(100) NOT NULL,
    time_limit_minutes INTEGER      NOT NULL CHECK (time_limit_minutes BETWEEN 1 AND 480),
    expected_outcome   VARCHAR(500),
    sort_order         INTEGER      NOT NULL CHECK (sort_order >= 0)
);
