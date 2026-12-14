CREATE TABLE app_user (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    username VARCHAR(32)  NOT NULL,
    password VARCHAR(100) NOT NULL,
    game     VARCHAR(64),
    PRIMARY KEY (id),
    CONSTRAINT uk_app_user_username UNIQUE (username)
);
