package com.baqollak.models.enums;

public enum Audience {

    PUBLIC("Everyone"),
    FOLLOWERS("Followers only");

    private final String label;

    Audience(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
