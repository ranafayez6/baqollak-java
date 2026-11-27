package com.baqollak.controllers;

import com.baqollak.dto.ProfileForm;
import com.baqollak.models.User;
import com.baqollak.security.CurrentUserProvider;
import com.baqollak.services.RelationService;
import com.baqollak.services.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SettingsController extends BaseController {

    private final UserService userService;
    private final RelationService relationService;

    public SettingsController(CurrentUserProvider currentUserProvider, UserService userService, RelationService relationService) {
        super(currentUserProvider);
        this.userService = userService;
        this.relationService = relationService;
    }

    @GetMapping("/settings")
    public String settings(Model model) {
        User me = requireUser();
        model.addAttribute("profileForm", ProfileForm.from(me));
        addLists(model, me);
        return "pages/settings";
    }

    @PostMapping("/settings/profile")
    public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileForm form, BindingResult result,
                                @RequestParam(value = "avatar", required = false) MultipartFile avatar,
                                Model model, RedirectAttributes redirect) {
        User me = requireUser();
        if (result.hasErrors()) {
            addLists(model, me);
            return "pages/settings";
        }
        userService.updateProfile(me, form, avatar);
        redirect.addFlashAttribute("success", "Profile saved ✅");
        return "redirect:/settings";
    }

    private void addLists(Model model, User me) {
        model.addAttribute("colors", User.COLORS);
        model.addAttribute("mutedUsers", relationService.mutedBy(me));
        model.addAttribute("blockedUsers", relationService.blockedBy(me));
    }
}
