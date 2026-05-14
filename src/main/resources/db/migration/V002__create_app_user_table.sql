-- Entity model: USER
-- Named app_user to avoid conflict with the Vaadin security "user" table created in V001.
CREATE SEQUENCE app_user_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE app_user
(
    id            BIGINT                   DEFAULT nextval('app_user_seq') PRIMARY KEY,
    email         VARCHAR(100)             NOT NULL UNIQUE,
    display_name  VARCHAR(100)             NOT NULL,
    password_hash VARCHAR(255)             NOT NULL,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL
);
