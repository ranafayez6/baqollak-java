package com.baqollak.controllers;

import com.baqollak.exceptions.ActionNotAllowedException;
import com.baqollak.models.User;
import com.baqollak.security.CurrentUserProvider;
import jakarta.servlet.http.HttpServletRequest;

import java.net.URI;

public abstract class BaseController {

    private final CurrentUserProvider currentUserProvider;

    protected BaseController(CurrentUserProvider currentUserProvider) {
        this.currentUserProvider = currentUserProvider;
    }

    protected User currentUserOrNull() {
        return currentUserProvider.get().orElse(null);
    }

    protected User requireUser() {
        return currentUserProvider.get().orElseThrow(() -> new ActionNotAllowedException("Please log in first."));
    }

    protected String redirectBack(HttpServletRequest request, String fallback) {
        return redirectBack(request, fallback, null);
    }

    protected String redirectBack(HttpServletRequest request, String fallback, String anchor) {
        String target = sameSiteReferer(request);
        if (target == null) target = fallback;
        return "redirect:" + target + (anchor == null ? "" : "#" + anchor);
    }

    protected String sameSiteReferer(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        if (referer == null) return null;
        try {
            URI uri = URI.create(referer);
            if (uri.getHost() != null && !uri.getHost().equalsIgnoreCase(request.getServerName())) return null;
            String path = uri.getRawPath() == null || uri.getRawPath().isEmpty() ? "/" : uri.getRawPath();
            return uri.getRawQuery() == null ? path : path + "?" + uri.getRawQuery();
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
