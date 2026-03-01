package com.example.bookblog.domain.auth.controller;

import com.example.bookblog.domain.auth.AuthSessionConst;
import com.example.bookblog.domain.auth.dto.LoginForm;
import com.example.bookblog.domain.auth.dto.SignupForm;
import com.example.bookblog.domain.auth.model.SessionUser;
import com.example.bookblog.domain.auth.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/auth/signup")
    public String signupForm(Model model) {
        if (!model.containsAttribute("signupForm")) {
            model.addAttribute("signupForm", new SignupForm());
        }
        return "auth/signup";
    }

    @PostMapping("/auth/signup")
    public String signup(
            @ModelAttribute("signupForm") SignupForm signupForm,
            RedirectAttributes redirectAttributes
    ) {
        try {
            authService.signup(signupForm);
            redirectAttributes.addFlashAttribute("message", "회원가입이 완료되었습니다. 로그인해 주세요.");
            return "redirect:/auth/login";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("signupError", e.getMessage());
            redirectAttributes.addFlashAttribute("signupForm", signupForm);
            return "redirect:/auth/signup";
        }
    }

    @GetMapping("/auth/login")
    public String loginForm(
            @RequestParam(required = false) String redirectTo,
            Model model
    ) {
        if (!model.containsAttribute("loginForm")) {
            LoginForm loginForm = new LoginForm();
            loginForm.setRedirectTo(normalizeRedirectTarget(redirectTo));
            model.addAttribute("loginForm", loginForm);
        }
        return "auth/login";
    }

    @PostMapping("/auth/login")
    public String login(
            @ModelAttribute("loginForm") LoginForm loginForm,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        Optional<SessionUser> sessionUser = authService.login(loginForm);
        if (sessionUser.isEmpty()) {
            redirectAttributes.addFlashAttribute("loginError", "아이디 또는 비밀번호가 올바르지 않습니다.");
            redirectAttributes.addFlashAttribute("loginForm", loginForm);
            return "redirect:/auth/login";
        }

        session.setAttribute(AuthSessionConst.LOGIN_USER, sessionUser.get());
        return "redirect:" + normalizeRedirectTarget(loginForm.getRedirectTo());
    }

    @PostMapping("/auth/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    private String normalizeRedirectTarget(String redirectTo) {
        if (redirectTo == null || redirectTo.isBlank()) {
            return "/";
        }
        if (!redirectTo.startsWith("/")) {
            return "/";
        }
        if (redirectTo.startsWith("//")) {
            return "/";
        }
        if ("/auth/login".equals(redirectTo)) {
            return "/";
        }
        return redirectTo;
    }
}
