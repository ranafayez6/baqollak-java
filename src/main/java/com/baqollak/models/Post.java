package com.baqollak.models;

import com.baqollak.models.enums.Audience;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "posts", indexes = {
        @Index(name = "idx_posts_author", columnList = "author_id"),
        @Index(name = "idx_posts_created", columnList = "created_at")
})
public class Post extends BaseEntity {

    public static final int MAX_LENGTH = 280;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User author;

    @Column(length = 600)
    private String text = "";

    @Column(name = "image_path")
    private String imagePath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Audience audience = Audience.PUBLIC;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reply_to_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Post replyTo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quote_of_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Post quoteOf;

    @Column(name = "is_reply", nullable = false)
    private boolean reply = false;

    @Column(name = "is_quote", nullable = false)
    private boolean quote = false;

    @OneToOne(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Poll poll;

    protected Post() {
    }

    public Post(User author, String text, Audience audience) {
        this.author = author;
        this.text = text == null ? "" : text.trim();
        this.audience = audience == null ? Audience.PUBLIC : audience;
    }

    public void markAsReplyTo(Post parent) {
        this.replyTo = parent;
        this.reply = true;
    }

    public void markAsQuoteOf(Post original) {
        this.quoteOf = original;
        this.quote = true;
    }

    public void attachPoll(Poll poll) {
        this.poll = poll;
    }

    public boolean isFollowersOnly() {
        return audience == Audience.FOLLOWERS;
    }

    public boolean isWrittenBy(User user) {
        return author != null && author.isSameAs(user);
    }

    public boolean hasImage() {
        return imagePath != null && !imagePath.isBlank();
    }

    public boolean isParentDeleted() {
        return reply && replyTo == null;
    }

    public boolean isQuoteDeleted() {
        return quote && quoteOf == null;
    }

    public User getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public Audience getAudience() {
        return audience;
    }

    public Post getReplyTo() {
        return replyTo;
    }

    public Post getQuoteOf() {
        return quoteOf;
    }

    public boolean isReply() {
        return reply;
    }

    public boolean isQuote() {
        return quote;
    }

    public Poll getPoll() {
        return poll;
    }
}
