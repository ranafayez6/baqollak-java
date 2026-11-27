package com.baqollak.controllers;

import com.baqollak.dto.PostForm;
import com.baqollak.models.User;
import com.baqollak.security.CurrentUserProvider;
import com.baqollak.services.FeedService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController extends BaseController {

    private final FeedService feedService;

    public HomeController(CurrentUserProvider currentUserProvider, FeedService feedService) {
        super(currentUserProvider);
        this.feedService = feedService;
    }

    @GetMapping("/")
    public String home(@RequestParam(defaultValue = "all") String tab, Model model) {
        User me = currentUserOrNull();
        boolean followingOnly = me != null && "following".equals(tab);
        model.addAttribute("tab", followingOnly ? "following" : "all");
        model.addAttribute("items", feedService.homeTimeline(me, followingOnly));
        model.addAttribute("postForm", new PostForm());
        return "pages/home";
    }
}
