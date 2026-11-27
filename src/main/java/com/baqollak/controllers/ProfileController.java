package com.baqollak.controllers;

import com.baqollak.models.User;
import com.baqollak.security.CurrentUserProvider;
import com.baqollak.services.FeedService;
import com.baqollak.services.RelationService;
import com.baqollak.services.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Set;

@Controller
public class ProfileController extends BaseController {

    private static final Set<String> TABS = Set.of("posts", "replies", "media", "likes");

    private final UserService userService;
    private final RelationService relationService;
    private final FeedService feedService;

    public ProfileController(CurrentUserProvider currentUserProvider, UserService userService,
                             RelationService relationService, FeedService feedService) {
        super(currentUserProvider);
        this.userService = userService;
        this.relationService = relationService;
        this.feedService = feedService;
    }

    @GetMapping("/u/{username}")
    public String profile(@PathVariable String username, @RequestParam(defaultValue = "posts") String tab, Model model) {
        User owner = userService.getByUsername(username);
        User me = currentUserOrNull();
        String activeTab = TABS.contains(tab) ? tab : "posts";
        boolean blockedMe = relationService.hasBlocked(owner, me);
        boolean iBlocked = relationService.hasBlocked(me, owner);

        model.addAttribute("owner", owner);
        model.addAttribute("tab", activeTab);
        model.addAttribute("isMe", owner.isSameAs(me));
        model.addAttribute("iFollow", relationService.isFollowing(me, owner));
        model.addAttribute("followsMe", relationService.isFollowing(owner, me));
        model.addAttribute("muted", relationService.hasMuted(me, owner));
        model.addAttribute("blockedMe", blockedMe);
        model.addAttribute("iBlocked", iBlocked);
        model.addAttribute("followerCount", relationService.followerCount(owner));
        model.addAttribute("followingCount", relationService.followingCount(owner));
        model.addAttribute("postCount", feedService.postCount(owner));
        if (!blockedMe && !iBlocked) {
            model.addAttribute("items", feedService.profileTimeline(owner, activeTab, me));
        }
        return "pages/profile";
    }

    @GetMapping("/u/{username}/followers")
    public String followers(@PathVariable String username, Model model) {
        User owner = userService.getByUsername(username);
        model.addAttribute("owner", owner);
        model.addAttribute("which", "followers");
        model.addAttribute("users", relationService.followersOf(owner));
        model.addAttribute("isMine", owner.isSameAs(currentUserOrNull()));
        return "pages/follow-list";
    }

    @GetMapping("/u/{username}/following")
    public String following(@PathVariable String username, Model model) {
        User owner = userService.getByUsername(username);
        model.addAttribute("owner", owner);
        model.addAttribute("which", "following");
        model.addAttribute("users", relationService.followingOf(owner));
        model.addAttribute("isMine", false);
        return "pages/follow-list";
    }

    @PostMapping("/u/{username}/follow")
    public String follow(@PathVariable String username, HttpServletRequest request, RedirectAttributes redirect) {
        User other = userService.getByUsername(username);
        relationService.follow(requireUser(), other);
        redirect.addFlashAttribute("success", "Following " + other.getName() + " ✨");
        return redirectBack(request, "/u/" + username);
    }

    @PostMapping("/u/{username}/unfollow")
    public String unfollow(@PathVariable String username, HttpServletRequest request) {
        relationService.unfollow(requireUser(), userService.getByUsername(username));
        return redirectBack(request, "/u/" + username);
    }

    @PostMapping("/u/{username}/remove-follower")
    public String removeFollower(@PathVariable String username, HttpServletRequest request, RedirectAttributes redirect) {
        relationService.removeFollower(requireUser(), userService.getByUsername(username));
        redirect.addFlashAttribute("success", "Follower removed");
        return redirectBack(request, "/u/" + username);
    }

    @PostMapping("/u/{username}/block")
    public String block(@PathVariable String username, HttpServletRequest request, RedirectAttributes redirect) {
        relationService.block(requireUser(), userService.getByUsername(username));
        redirect.addFlashAttribute("success", "Blocked @" + username + " 🚫");
        return redirectBack(request, "/u/" + username);
    }

    @PostMapping("/u/{username}/unblock")
    public String unblock(@PathVariable String username, HttpServletRequest request, RedirectAttributes redirect) {
        relationService.unblock(requireUser(), userService.getByUsername(username));
        redirect.addFlashAttribute("success", "Unblocked @" + username);
        return redirectBack(request, "/u/" + username);
    }

    @PostMapping("/u/{username}/mute")
    public String mute(@PathVariable String username, HttpServletRequest request, RedirectAttributes redirect) {
        relationService.mute(requireUser(), userService.getByUsername(username));
        redirect.addFlashAttribute("success", "Muted @" + username + " 🔇");
        return redirectBack(request, "/u/" + username);
    }

    @PostMapping("/u/{username}/unmute")
    public String unmute(@PathVariable String username, HttpServletRequest request, RedirectAttributes redirect) {
        relationService.unmute(requireUser(), userService.getByUsername(username));
        redirect.addFlashAttribute("success", "Unmuted @" + username + " 🔊");
        return redirectBack(request, "/u/" + username);
    }
}
