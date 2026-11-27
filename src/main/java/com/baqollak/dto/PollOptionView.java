package com.baqollak.dto;

public class PollOptionView {

    private final Long id;
    private final String text;
    private final long votes;
    private final int percent;
    private final boolean mine;

    public PollOptionView(Long id, String text, long votes, int percent, boolean mine) {
        this.id = id;
        this.text = text;
        this.votes = votes;
        this.percent = percent;
        this.mine = mine;
    }

    public Long getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public long getVotes() {
        return votes;
    }

    public int getPercent() {
        return percent;
    }

    public boolean isMine() {
        return mine;
    }
}
