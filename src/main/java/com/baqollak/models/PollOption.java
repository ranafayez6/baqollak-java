package com.baqollak.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "poll_options")
public class PollOption extends BaseEntity {

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "poll_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Poll poll;

    @Column(nullable = false, length = 25)
    private String text;

    @Column(nullable = false)
    private int position;

    protected PollOption() {
    }

    public PollOption(Poll poll, String text, int position) {
        this.poll = poll;
        this.text = text;
        this.position = position;
    }

    public Poll getPoll() {
        return poll;
    }

    public String getText() {
        return text;
    }

    public int getPosition() {
        return position;
    }
}
