package com.baqollak.models;

import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@MappedSuperclass
public abstract class UserRelation extends BaseEntity {

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "target_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User target;

    protected UserRelation() {
    }

    protected UserRelation(User user, User target) {
        if (user.isSameAs(target)) {
            throw new IllegalArgumentException("A user cannot do this to themselves");
        }
        this.user = user;
        this.target = target;
    }

    public User getUser() {
        return user;
    }

    public User getTarget() {
        return target;
    }
}
