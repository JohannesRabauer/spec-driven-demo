CREATE SEQUENCE agenda_item_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE agenda_item
(
    id                 BIGINT      DEFAULT nextval('agenda_item_seq') PRIMARY KEY,
    meeting_id         BIGINT      NOT NULL REFERENCES meeting (id),
    title              VARCHAR(100) NOT NULL,
    time_limit_minutes INTEGER     NOT NULL CHECK (time_limit_minutes BETWEEN 1 AND 480),
    status             VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'ACTIVE', 'COMPLETED', 'SKIPPED')),
    sort_order         INTEGER     NOT NULL CHECK (sort_order >= 0)
);
