package com.baqollak.dto;

import java.util.List;

public class PollView {

    private final Long postId;
    private final List<PollOptionView> options;
    private final long totalVotes;
    private final boolean showResults;
    private final boolean open;
    private final String timeLeft;

    public PollView(Long postId, List<PollOptionView> options, long totalVotes, boolean showResults, boolean open, String timeLeft) {
        this.postId = postId;
        this.options = options;
        this.totalVotes = totalVotes;
        this.showResults = showResults;
        this.open = open;
        this.timeLeft = timeLeft;
    }

    public Long getPostId() {
        return postId;
    }

    public List<PollOptionView> getOptions() {
        return options;
    }

    public long getTotalVotes() {
        return totalVotes;
    }

    public boolean isShowResults() {
        return showResults;
    }

    public boolean isOpen() {
        return open;
    }

    public String getTimeLeft() {
        return timeLeft;
    }
}
