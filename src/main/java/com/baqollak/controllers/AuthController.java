package com.baqollak.controllers;

import com.baqollak.dto.SignupForm;
import com.baqollak.exceptions.ActionNotAllowedException;
import com.baqollak.security.CurrentUserProvider;
import com.baqollak.services.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController extends BaseController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public AuthController(CurrentUserProvider currentUserProvider, UserService userService,
                          AuthenticationManager authenticationManager, SecurityContextRepository securityContextRepository) {
        super(currentUserProvider);
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    @GetMapping("/login")
    public String login() {
        if (currentUserOrNull() != null) return "redirect:/";
        return "pages/login";
    }

    @GetMapping("/signup")
    public String signupPage(Model model) {
        if (currentUserOrNull() != null) return "redirect:/";
        model.addAttribute("form", new SignupForm());
        return "pages/signup";
    }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute("form") SignupForm form, BindingResult result,
                         HttpServletRequest request, HttpServletResponse response,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "pages/signup";
        }
        try {
            userService.register(form);
        } catch (ActionNotAllowedException e) {
            model.addAttribute("formError", e.getMessage());
            return "pages/signup";
        }
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(form.getUsername().trim(), form.getPassword()));
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
        redirect.addFlashAttribute("success", "Welcome to بقولك ايه, " + form.getName().trim() + " 🎉");
        return "redirect:/";
    }
}
