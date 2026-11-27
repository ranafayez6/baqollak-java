package com.baqollak.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "reposts", uniqueConstraints = @UniqueConstraint(name = "uk_repost_user_post", columnNames = {"user_id", "post_id"}))
public class Repost extends PostInteraction {

    protected Repost() {
    }

    public Repost(User user, Post post) {
        super(user, post);
    }
}
