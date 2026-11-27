package com.baqollak.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "mutes", uniqueConstraints = @UniqueConstraint(name = "uk_mute", columnNames = {"user_id", "target_id"}))
public class Mute extends UserRelation {

    protected Mute() {
    }

    public Mute(User muter, User muted) {
        super(muter, muted);
    }
}
