package com.baqollak.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "blocks", uniqueConstraints = @UniqueConstraint(name = "uk_block", columnNames = {"user_id", "target_id"}))
public class Block extends UserRelation {

    protected Block() {
    }

    public Block(User blocker, User blocked) {
        super(blocker, blocked);
    }
}
