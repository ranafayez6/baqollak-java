CREATE DATABASE IF NOT EXISTS baqollak CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE baqollak;

CREATE TABLE users (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at      DATETIME(6)  NOT NULL,
    name            VARCHAR(40)  NOT NULL,
    username        VARCHAR(15)  NOT NULL UNIQUE,
    email           VARCHAR(120) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    bio             VARCHAR(160) DEFAULT '',
    location        VARCHAR(40)  DEFAULT '',
    website         VARCHAR(100) DEFAULT '',
    color           VARCHAR(7)   NOT NULL,
    avatar_path     VARCHAR(255),
    verified        BIT          NOT NULL DEFAULT 0,
    pinned_post_id  BIGINT UNIQUE
) ENGINE = InnoDB;

CREATE TABLE posts (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at   DATETIME(6) NOT NULL,
    author_id    BIGINT      NOT NULL,
    text         VARCHAR(600),
    image_path   VARCHAR(255),
    audience     ENUM ('PUBLIC', 'FOLLOWERS') NOT NULL,
    reply_to_id  BIGINT,
    quote_of_id  BIGINT,
    is_reply     BIT NOT NULL DEFAULT 0,
    is_quote     BIT NOT NULL DEFAULT 0,
    INDEX idx_posts_author (author_id),
    INDEX idx_posts_created (created_at),
    CONSTRAINT fk_posts_author   FOREIGN KEY (author_id)   REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_posts_reply_to FOREIGN KEY (reply_to_id) REFERENCES posts (id) ON DELETE SET NULL,
    CONSTRAINT fk_posts_quote_of FOREIGN KEY (quote_of_id) REFERENCES posts (id) ON DELETE SET NULL
) ENGINE = InnoDB;

ALTER TABLE users
    ADD CONSTRAINT fk_users_pinned_post FOREIGN KEY (pinned_post_id) REFERENCES posts (id) ON DELETE SET NULL;

CREATE TABLE polls (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at  DATETIME(6) NOT NULL,
    post_id     BIGINT      NOT NULL UNIQUE,
    ends_at     DATETIME(6) NOT NULL,
    CONSTRAINT fk_polls_post FOREIGN KEY (post_id) REFERENCES posts (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE poll_options (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at  DATETIME(6) NOT NULL,
    poll_id     BIGINT      NOT NULL,
    text        VARCHAR(25) NOT NULL,
    position    INT         NOT NULL,
    CONSTRAINT fk_options_poll FOREIGN KEY (poll_id) REFERENCES polls (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE poll_votes (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at  DATETIME(6) NOT NULL,
    user_id     BIGINT      NOT NULL,
    poll_id     BIGINT      NOT NULL,
    option_id   BIGINT      NOT NULL,
    CONSTRAINT uk_vote_user_poll UNIQUE (user_id, poll_id),
    CONSTRAINT fk_votes_user   FOREIGN KEY (user_id)   REFERENCES users (id)        ON DELETE CASCADE,
    CONSTRAINT fk_votes_poll   FOREIGN KEY (poll_id)   REFERENCES polls (id)        ON DELETE CASCADE,
    CONSTRAINT fk_votes_option FOREIGN KEY (option_id) REFERENCES poll_options (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE post_likes (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at  DATETIME(6) NOT NULL,
    user_id     BIGINT      NOT NULL,
    post_id     BIGINT      NOT NULL,
    CONSTRAINT uk_like_user_post UNIQUE (user_id, post_id),
    CONSTRAINT fk_likes_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_likes_post FOREIGN KEY (post_id) REFERENCES posts (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE reposts (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at  DATETIME(6) NOT NULL,
    user_id     BIGINT      NOT NULL,
    post_id     BIGINT      NOT NULL,
    CONSTRAINT uk_repost_user_post UNIQUE (user_id, post_id),
    CONSTRAINT fk_reposts_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_reposts_post FOREIGN KEY (post_id) REFERENCES posts (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE bookmarks (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at  DATETIME(6) NOT NULL,
    user_id     BIGINT      NOT NULL,
    post_id     BIGINT      NOT NULL,
    CONSTRAINT uk_bookmark_user_post UNIQUE (user_id, post_id),
    CONSTRAINT fk_bookmarks_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_bookmarks_post FOREIGN KEY (post_id) REFERENCES posts (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE follows (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at  DATETIME(6) NOT NULL,
    user_id     BIGINT      NOT NULL,
    target_id   BIGINT      NOT NULL,
    CONSTRAINT uk_follow UNIQUE (user_id, target_id),
    CONSTRAINT fk_follows_user   FOREIGN KEY (user_id)   REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_follows_target FOREIGN KEY (target_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE blocks (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at  DATETIME(6) NOT NULL,
    user_id     BIGINT      NOT NULL,
    target_id   BIGINT      NOT NULL,
    CONSTRAINT uk_block UNIQUE (user_id, target_id),
    CONSTRAINT fk_blocks_user   FOREIGN KEY (user_id)   REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_blocks_target FOREIGN KEY (target_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE mutes (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at  DATETIME(6) NOT NULL,
    user_id     BIGINT      NOT NULL,
    target_id   BIGINT      NOT NULL,
    CONSTRAINT uk_mute UNIQUE (user_id, target_id),
    CONSTRAINT fk_mutes_user   FOREIGN KEY (user_id)   REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_mutes_target FOREIGN KEY (target_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE notifications (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at    DATETIME(6) NOT NULL,
    recipient_id  BIGINT      NOT NULL,
    actor_id      BIGINT      NOT NULL,
    type          ENUM ('LIKE', 'REPOST', 'REPLY', 'QUOTE', 'FOLLOW', 'MENTION') NOT NULL,
    post_id       BIGINT,
    is_read       BIT NOT NULL DEFAULT 0,
    INDEX idx_notifications_recipient (recipient_id),
    CONSTRAINT fk_notif_recipient FOREIGN KEY (recipient_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_notif_actor     FOREIGN KEY (actor_id)     REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_notif_post      FOREIGN KEY (post_id)      REFERENCES posts (id) ON DELETE CASCADE
) ENGINE = InnoDB;
