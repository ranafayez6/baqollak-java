package com.baqollak.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "polls")
public class Poll extends BaseEntity {

    public static final int MIN_OPTIONS = 2;
    public static final int MAX_OPTIONS = 4;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false, unique = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Post post;

    @Column(name = "ends_at", nullable = false)
    private LocalDateTime endsAt;

    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<PollOption> options = new ArrayList<>();

    protected Poll() {
    }

    public Poll(Post post, List<String> choices, Duration length) {
        this.post = post;
        this.endsAt = LocalDateTime.now().plus(length);
        int position = 0;
        for (String choice : choices) {
            options.add(new PollOption(this, choice, position++));
        }
    }

    public boolean isOpen() {
        return LocalDateTime.now().isBefore(endsAt);
    }

    public String getTimeLeft() {
        if (!isOpen()) return "Final results";
        Duration left = Duration.between(LocalDateTime.now(), endsAt);
        if (left.toHours() >= 1) return left.toHours() + "h left";
        return Math.max(1, left.toMinutes()) + "m left";
    }

    public Post getPost() {
        return post;
    }

    public LocalDateTime getEndsAt() {
        return endsAt;
    }

    public List<PollOption> getOptions() {
        return options;
    }
}
