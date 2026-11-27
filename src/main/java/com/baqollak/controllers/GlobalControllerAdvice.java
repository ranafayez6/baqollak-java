package com.baqollak.controllers;

import com.baqollak.exceptions.ActionNotAllowedException;
import com.baqollak.models.User;
import com.baqollak.security.CurrentUserProvider;
import com.baqollak.services.FeedService;
import com.baqollak.services.NotificationService;
import com.baqollak.services.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.support.RequestContextUtils;

@ControllerAdvice
public class GlobalControllerAdvice extends BaseController {

    private final NotificationService notificationService;
    private final FeedService feedService;
    private final UserService userService;

    public GlobalControllerAdvice(CurrentUserProvider currentUserProvider, NotificationService notificationService,
                                  FeedService feedService, UserService userService) {
        super(currentUserProvider);
        this.notificationService = notificationService;
        this.feedService = feedService;
        this.userService = userService;
    }

    @ModelAttribute
    public void addCommonAttributes(Model model, HttpServletRequest request) {
        User me = currentUserOrNull();
        model.addAttribute("currentUser", me);
        model.addAttribute("currentPath", request.getRequestURI());
        if (!"GET".equals(request.getMethod())) return;
        model.addAttribute("unreadCount", notificationService.unreadCount(me));
        model.addAttribute("trends", feedService.trends(me, 6));
        model.addAttribute("suggestions", userService.suggestions(me, 3));
    }

    @ExceptionHandler(ActionNotAllowedException.class)
    public ModelAndView handleNotAllowed(ActionNotAllowedException ex, HttpServletRequest request, HttpServletResponse response) {
        return failBack(ex.getMessage(), request, response);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ModelAndView handleTooLarge(HttpServletRequest request, HttpServletResponse response) {
        return failBack("That image is too big (max 5 MB).", request, response);
    }

    private ModelAndView failBack(String message, HttpServletRequest request, HttpServletResponse response) {
        if ("GET".equals(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            ModelAndView mav = new ModelAndView("error");
            mav.addObject("status", 403);
            mav.addObject("message", message);
            mav.addObject("currentUser", currentUserOrNull());
            return mav;
        }
        RequestContextUtils.getOutputFlashMap(request).put("error", message);
        return new ModelAndView(redirectBack(request, "/"));
    }
}
