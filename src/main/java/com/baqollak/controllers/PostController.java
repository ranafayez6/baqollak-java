package com.baqollak.controllers;

import com.baqollak.dto.PostForm;
import com.baqollak.models.Post;
import com.baqollak.models.User;
import com.baqollak.security.CurrentUserProvider;
import com.baqollak.services.FeedService;
import com.baqollak.services.InteractionService;
import com.baqollak.services.PostService;
import com.baqollak.services.PrivacyService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Set;

@Controller
public class PostController extends BaseController {

    private static final Set<String> TABS = Set.of("replies", "quotes", "reposts", "likes");

    private final PostService postService;
    private final FeedService feedService;
    private final InteractionService interactionService;
    private final PrivacyService privacyService;

    public PostController(CurrentUserProvider currentUserProvider, PostService postService, FeedService feedService,
                          InteractionService interactionService, PrivacyService privacyService) {
        super(currentUserProvider);
        this.postService = postService;
        this.feedService = feedService;
        this.interactionService = interactionService;
        this.privacyService = privacyService;
    }

    @PostMapping("/posts")
    public String create(@ModelAttribute PostForm form,
                         @RequestParam(value = "image", required = false) MultipartFile image,
                         RedirectAttributes redirect) {
        Post post = postService.create(requireUser(), form, image);
        redirect.addFlashAttribute("success", post.isReply() ? "Reply sent 💬" : "Posted! 🎉");
        if (form.getReplyTo() != null) {
            return "redirect:/posts/" + form.getReplyTo();
        }
        return "redirect:/";
    }

    @GetMapping("/posts/{id}")
    public String show(@PathVariable Long id, Model model) {
        return showTab(id, "replies", model);
    }

    @GetMapping("/posts/{id}/{tab}")
    public String showTab(@PathVariable Long id, @PathVariable String tab, Model model) {
        User me = currentUserOrNull();
        Post post = postService.getById(id);
        String hiddenReason = privacyService.whyHidden(post, me);
        model.addAttribute("hiddenReason", hiddenReason);
        if (hiddenReason != null) {
            return "pages/post";
        }
        String activeTab = TABS.contains(tab) ? tab : "replies";
        model.addAttribute("tab", activeTab);
        model.addAttribute("view", feedService.view(post, me));
        model.addAttribute("thread", feedService.thread(post, me));
        switch (activeTab) {
            case "quotes" -> model.addAttribute("posts", feedService.quotes(post, me));
            case "likes" -> model.addAttribute("users", interactionService.likersOf(post));
            case "reposts" -> model.addAttribute("users", interactionService.repostersOf(post));
            default -> model.addAttribute("posts", feedService.replies(post, me));
        }
        PostForm form = new PostForm();
        form.setReplyTo(post.getId());
        model.addAttribute("postForm", form);
        return "pages/post";
    }

    @GetMapping("/compose")
    public String compose(@RequestParam(required = false) Long replyTo,
                          @RequestParam(required = false) Long quoteOf, Model model) {
        User me = requireUser();
        PostForm form = new PostForm();
        if (replyTo != null) {
            form.setReplyTo(replyTo);
            model.addAttribute("context", feedService.view(postService.getVisible(replyTo, me), me));
        } else if (quoteOf != null) {
            form.setQuoteOf(quoteOf);
            model.addAttribute("quoted", feedService.view(postService.getVisible(quoteOf, me), me));
        }
        model.addAttribute("postForm", form);
        return "pages/compose";
    }

    @PostMapping("/posts/{id}/like")
    public String like(@PathVariable Long id, HttpServletRequest request) {
        interactionService.toggleLike(requireUser(), id);
        return redirectBack(request, "/posts/" + id, "p" + id);
    }

    @PostMapping("/posts/{id}/repost")
    public String repost(@PathVariable Long id, HttpServletRequest request, RedirectAttributes redirect) {
        boolean on = interactionService.toggleRepost(requireUser(), id);
        redirect.addFlashAttribute("success", on ? "Reposted 🔁" : "Repost removed");
        return redirectBack(request, "/posts/" + id, "p" + id);
    }

    @PostMapping("/posts/{id}/bookmark")
    public String bookmark(@PathVariable Long id, HttpServletRequest request, RedirectAttributes redirect) {
        boolean on = interactionService.toggleBookmark(requireUser(), id);
        redirect.addFlashAttribute("success", on ? "Saved to bookmarks 📌" : "Removed from bookmarks");
        return redirectBack(request, "/posts/" + id, "p" + id);
    }

    @PostMapping("/posts/{id}/vote")
    public String vote(@PathVariable Long id, @RequestParam Long optionId, HttpServletRequest request) {
        interactionService.vote(requireUser(), id, optionId);
        return redirectBack(request, "/posts/" + id, "p" + id);
    }

    @PostMapping("/posts/{id}/pin")
    public String pin(@PathVariable Long id, HttpServletRequest request, RedirectAttributes redirect) {
        boolean pinned = postService.togglePin(requireUser(), id);
        redirect.addFlashAttribute("success", pinned ? "Pinned to your profile 📌" : "Unpinned");
        return redirectBack(request, "/posts/" + id);
    }

    @PostMapping("/posts/{id}/delete")
    public String delete(@PathVariable Long id, HttpServletRequest request, RedirectAttributes redirect) {
        postService.delete(requireUser(), id);
        redirect.addFlashAttribute("success", "Post deleted 🗑️");
        String back = sameSiteReferer(request);
        if (back == null || back.startsWith("/posts/" + id)) return "redirect:/";
        return "redirect:" + back;
    }
}
