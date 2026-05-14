CREATE SEQUENCE invitation_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE invitation
(
    id         BIGINT      DEFAULT nextval('invitation_seq') PRIMARY KEY,
    meeting_id BIGINT      NOT NULL REFERENCES meeting (id),
    user_id    BIGINT      NOT NULL REFERENCES app_user (id),
    role       VARCHAR(20) NOT NULL CHECK (role IN ('ORGANIZER', 'FACILITATOR', 'PARTICIPANT')),
    status     VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'ACCEPTED', 'DECLINED')),
    UNIQUE (meeting_id, user_id)
);
