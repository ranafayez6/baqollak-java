package com.baqollak.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "bookmarks", uniqueConstraints = @UniqueConstraint(name = "uk_bookmark_user_post", columnNames = {"user_id", "post_id"}))
public class Bookmark extends PostInteraction {

    protected Bookmark() {
    }

    public Bookmark(User user, Post post) {
        super(user, post);
    }
}
