package com.baqollak.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "follows", uniqueConstraints = @UniqueConstraint(name = "uk_follow", columnNames = {"user_id", "target_id"}))
public class Follow extends UserRelation {

    protected Follow() {
    }

    public Follow(User follower, User followed) {
        super(follower, followed);
    }

    public User getFollower() {
        return getUser();
    }

    public User getFollowed() {
        return getTarget();
    }
}
