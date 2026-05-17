CREATE SEQUENCE user_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE "user"
(
    id            BIGINT DEFAULT nextval('user_seq') PRIMARY KEY,
    email         VARCHAR(100) NOT NULL UNIQUE,
    display_name  VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMP    NOT NULL
);

CREATE TABLE user_role
(
    user_id BIGINT       NOT NULL REFERENCES "user" (id),
    role    VARCHAR(100) NOT NULL,
    PRIMARY KEY (user_id, role)
);
