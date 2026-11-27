package com.baqollak.controllers;

import com.baqollak.models.User;
import com.baqollak.security.CurrentUserProvider;
import com.baqollak.services.NotificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class NotificationController extends BaseController {

    private final NotificationService notificationService;

    public NotificationController(CurrentUserProvider currentUserProvider, NotificationService notificationService) {
        super(currentUserProvider);
        this.notificationService = notificationService;
    }

    @GetMapping("/notifications")
    public String notifications(Model model) {
        User me = requireUser();
        model.addAttribute("notifications", notificationService.forUser(me));
        notificationService.markAllRead(me);
        model.addAttribute("unreadCount", 0L);
        return "pages/notifications";
    }
}
