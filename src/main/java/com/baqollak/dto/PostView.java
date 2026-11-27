package com.baqollak.dto;

import com.baqollak.models.Post;
import com.baqollak.models.User;

public class PostView {

    private final Post post;
    private final long replyCount;
    private final long repostCount;
    private final long quoteCount;
    private final long likeCount;
    private final boolean liked;
    private final boolean reposted;
    private final boolean bookmarked;
    private final boolean mine;
    private final boolean pinned;
    private final PostView quoted;
    private final boolean quoteUnavailable;
    private final PollView poll;

    public PostView(Post post, long replyCount, long repostCount, long quoteCount, long likeCount,
                    boolean liked, boolean reposted, boolean bookmarked, boolean mine, boolean pinned,
                    PostView quoted, boolean quoteUnavailable, PollView poll) {
        this.post = post;
        this.replyCount = replyCount;
        this.repostCount = repostCount;
        this.quoteCount = quoteCount;
        this.likeCount = likeCount;
        this.liked = liked;
        this.reposted = reposted;
        this.bookmarked = bookmarked;
        this.mine = mine;
        this.pinned = pinned;
        this.quoted = quoted;
        this.quoteUnavailable = quoteUnavailable;
        this.poll = poll;
    }

    public Post getPost() {
        return post;
    }

    public User getAuthor() {
        return post.getAuthor();
    }

    public long getReplyCount() {
        return replyCount;
    }

    public long getRepostCount() {
        return repostCount;
    }

    public long getQuoteCount() {
        return quoteCount;
    }

    public long getShareCount() {
        return repostCount + quoteCount;
    }

    public long getLikeCount() {
        return likeCount;
    }

    public boolean isLiked() {
        return liked;
    }

    public boolean isReposted() {
        return reposted;
    }

    public boolean isBookmarked() {
        return bookmarked;
    }

    public boolean isMine() {
        return mine;
    }

    public boolean isPinned() {
        return pinned;
    }

    public PostView getQuoted() {
        return quoted;
    }

    public boolean isQuoteUnavailable() {
        return quoteUnavailable;
    }

    public PollView getPoll() {
        return poll;
    }
}
