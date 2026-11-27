package com.baqollak.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "post_likes", uniqueConstraints = @UniqueConstraint(name = "uk_like_user_post", columnNames = {"user_id", "post_id"}))
public class PostLike extends PostInteraction {

    protected PostLike() {
    }

    public PostLike(User user, Post post) {
        super(user, post);
    }
}
