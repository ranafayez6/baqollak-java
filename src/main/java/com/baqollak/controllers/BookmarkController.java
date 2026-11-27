package com.baqollak.controllers;

import com.baqollak.security.CurrentUserProvider;
import com.baqollak.services.FeedService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BookmarkController extends BaseController {

    private final FeedService feedService;

    public BookmarkController(CurrentUserProvider currentUserProvider, FeedService feedService) {
        super(currentUserProvider);
        this.feedService = feedService;
    }

    @GetMapping("/bookmarks")
    public String bookmarks(Model model) {
        model.addAttribute("posts", feedService.bookmarks(requireUser()));
        return "pages/bookmarks";
    }
}
