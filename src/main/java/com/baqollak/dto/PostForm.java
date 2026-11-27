package com.baqollak.dto;

import com.baqollak.models.enums.Audience;

import java.util.ArrayList;
import java.util.List;

public class PostForm {

    private String text = "";
    private Audience audience = Audience.PUBLIC;
    private Long replyTo;
    private Long quoteOf;
    private boolean pollEnabled;
    private String option1;
    private String option2;
    private String option3;
    private String option4;

    public List<String> getPollChoices() {
        List<String> choices = new ArrayList<>();
        for (String option : new String[]{option1, option2, option3, option4}) {
            if (option != null && !option.isBlank()) {
                choices.add(option.trim());
            }
        }
        return choices;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Audience getAudience() {
        return audience;
    }

    public void setAudience(Audience audience) {
        this.audience = audience;
    }

    public Long getReplyTo() {
        return replyTo;
    }

    public void setReplyTo(Long replyTo) {
        this.replyTo = replyTo;
    }

    public Long getQuoteOf() {
        return quoteOf;
    }

    public void setQuoteOf(Long quoteOf) {
        this.quoteOf = quoteOf;
    }

    public boolean isPollEnabled() {
        return pollEnabled;
    }

    public void setPollEnabled(boolean pollEnabled) {
        this.pollEnabled = pollEnabled;
    }

    public String getOption1() {
        return option1;
    }

    public void setOption1(String option1) {
        this.option1 = option1;
    }

    public String getOption2() {
        return option2;
    }

    public void setOption2(String option2) {
        this.option2 = option2;
    }

    public String getOption3() {
        return option3;
    }

    public void setOption3(String option3) {
        this.option3 = option3;
    }

    public String getOption4() {
        return option4;
    }

    public void setOption4(String option4) {
        this.option4 = option4;
    }
}
