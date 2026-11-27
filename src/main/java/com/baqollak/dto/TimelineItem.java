package com.baqollak.dto;

import com.baqollak.models.User;

import java.time.LocalDateTime;

public class TimelineItem {

    private final PostView view;
    private final User repostedBy;
    private final boolean pinned;
    private final LocalDateTime sortTime;

    private TimelineItem(PostView view, User repostedBy, boolean pinned, LocalDateTime sortTime) {
        this.view = view;
        this.repostedBy = repostedBy;
        this.pinned = pinned;
        this.sortTime = sortTime;
    }

    public static TimelineItem post(PostView view) {
        return new TimelineItem(view, null, false, view.getPost().getCreatedAt());
    }

    public static TimelineItem repost(PostView view, User by, LocalDateTime at) {
        return new TimelineItem(view, by, false, at);
    }

    public static TimelineItem pinned(PostView view) {
        return new TimelineItem(view, null, true, view.getPost().getCreatedAt());
    }

    public PostView getView() {
        return view;
    }

    public User getRepostedBy() {
        return repostedBy;
    }

    public boolean isRepost() {
        return repostedBy != null;
    }

    public boolean isPinned() {
        return pinned;
    }

    public LocalDateTime getSortTime() {
        return sortTime;
    }
}
