package com.baqollak.dto;

public class Trend {

    private final String tag;
    private final long count;

    public Trend(String tag, long count) {
        this.tag = tag;
        this.count = count;
    }

    public String getTag() {
        return tag;
    }

    public long getCount() {
        return count;
    }
}
