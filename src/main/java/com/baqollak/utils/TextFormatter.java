package com.baqollak.utils;

import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component("fmt")
public class TextFormatter {

    private static final Pattern TOKENS = Pattern.compile("(https?://\\S+)|#([\\p{L}\\p{N}_]+)|@([A-Za-z0-9_]{2,20})");
    private static final DateTimeFormatter FULL = DateTimeFormatter.ofPattern("h:mm a · MMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);
    private static final DateTimeFormatter MONTH_YEAR = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);

    public String rich(String text) {
        if (text == null || text.isEmpty()) return "";
        StringBuilder out = new StringBuilder();
        Matcher m = TOKENS.matcher(text);
        int last = 0;
        while (m.find()) {
            out.append(escape(text.substring(last, m.start())));
            if (m.group(1) != null) {
                String url = m.group(1);
                String shown = url.replaceFirst("^https?://", "");
                if (shown.length() > 32) shown = shown.substring(0, 32) + "…";
                out.append("<a class=\"lnk\" href=\"").append(escape(url))
                        .append("\" target=\"_blank\" rel=\"noopener noreferrer\">").append(escape(shown)).append("</a>");
            } else if (m.group(2) != null) {
                String tag = m.group(2);
                out.append("<a class=\"tag\" href=\"/explore?q=")
                        .append(UriUtils.encodeQueryParam("#" + tag, StandardCharsets.UTF_8))
                        .append("\">#").append(escape(tag)).append("</a>");
            } else {
                String handle = m.group(3);
                out.append("<a class=\"mention\" href=\"/u/").append(handle).append("\">@").append(handle).append("</a>");
            }
            last = m.end();
        }
        out.append(escape(text.substring(last)));
        return out.toString();
    }

    public String timeAgo(LocalDateTime time) {
        if (time == null) return "";
        Duration d = Duration.between(time, LocalDateTime.now());
        long seconds = d.getSeconds();
        if (seconds < 45) return "now";
        if (seconds < 3600) return Math.max(1, Math.round(seconds / 60.0)) + "m";
        if (seconds < 86400) return Math.round(seconds / 3600.0) + "h";
        if (seconds < 7 * 86400) return Math.round(seconds / 86400.0) + "d";
        return time.format(SHORT);
    }

    public String fullDate(LocalDateTime time) {
        return time == null ? "" : time.format(FULL);
    }

    public String monthYear(LocalDateTime time) {
        return time == null ? "" : time.format(MONTH_YEAR);
    }

    public String count(long value) {
        if (value < 10_000) return NumberFormat.getIntegerInstance(Locale.ENGLISH).format(value);
        if (value < 1_000_000) return trim(value / 1000.0) + "K";
        return trim(value / 1_000_000.0) + "M";
    }

    public String plural(long value, String word) {
        return count(value) + " " + (value == 1 ? word : word + "s");
    }

    public String encode(String value) {
        return value == null ? "" : UriUtils.encodeQueryParam(value, StandardCharsets.UTF_8);
    }

    private String trim(double value) {
        String s = String.format(Locale.ENGLISH, "%.1f", value);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }

    private String escape(String value) {
        return HtmlUtils.htmlEscape(value, "UTF-8");
    }
}
