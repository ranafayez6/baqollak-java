package com.baqollak.controllers;

import com.baqollak.models.User;
import com.baqollak.security.CurrentUserProvider;
import com.baqollak.services.FeedService;
import com.baqollak.services.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ExploreController extends BaseController {

    private final FeedService feedService;
    private final UserService userService;

    public ExploreController(CurrentUserProvider currentUserProvider, FeedService feedService, UserService userService) {
        super(currentUserProvider);
        this.feedService = feedService;
        this.userService = userService;
    }

    @GetMapping("/explore")
    public String explore(@RequestParam(defaultValue = "") String q,
                          @RequestParam(defaultValue = "posts") String t, Model model) {
        User me = currentUserOrNull();
        String query = q.trim();
        model.addAttribute("q", query);
        model.addAttribute("t", "people".equals(t) ? "people" : "posts");
        if (query.isEmpty()) {
            model.addAttribute("topTrends", feedService.trends(me, 10));
            model.addAttribute("people", userService.everyoneVisibleTo(me));
        } else {
            model.addAttribute("posts", feedService.search(query, me));
            model.addAttribute("people", userService.search(query, me));
        }
        return "pages/explore";
    }
}
