package com.example.bookblog.domain.auth.controller;

import com.example.bookblog.domain.auth.AuthSessionConst;
import com.example.bookblog.domain.auth.dto.FindUsernameForm;
import com.example.bookblog.domain.auth.dto.LoginForm;
import com.example.bookblog.domain.auth.dto.ResetPasswordForm;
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

    @GetMapping("/auth/find-id")
    public String findIdForm(Model model) {
        if (!model.containsAttribute("findUsernameForm")) {
            model.addAttribute("findUsernameForm", new FindUsernameForm());
        }
        return "auth/find-id";
    }

    @PostMapping("/auth/find-id")
    public String findId(
            @ModelAttribute("findUsernameForm") FindUsernameForm form,
            RedirectAttributes redirectAttributes
    ) {
        String email = form.getEmail() == null ? "" : form.getEmail().trim();
        if (email.isEmpty()) {
            redirectAttributes.addFlashAttribute("findIdError", "이메일을 입력해 주세요.");
            redirectAttributes.addFlashAttribute("findUsernameForm", form);
            return "redirect:/auth/find-id";
        }

        return authService.findUsernameByEmail(email)
                .map(username -> {
                    redirectAttributes.addFlashAttribute(
                            "findIdMessage",
                            "가입된 아이디는 '" + username + "' 입니다."
                    );
                    return "redirect:/auth/find-id";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("findIdError", "일치하는 계정을 찾을 수 없습니다.");
                    redirectAttributes.addFlashAttribute("findUsernameForm", form);
                    return "redirect:/auth/find-id";
                });
    }

    @GetMapping("/auth/reset-password")
    public String resetPasswordForm(Model model) {
        if (!model.containsAttribute("resetPasswordForm")) {
            model.addAttribute("resetPasswordForm", new ResetPasswordForm());
        }
        return "auth/reset-password";
    }

    @PostMapping("/auth/reset-password")
    public String resetPassword(
            @ModelAttribute("resetPasswordForm") ResetPasswordForm form,
            RedirectAttributes redirectAttributes
    ) {
        try {
            authService.resetPassword(
                    form.getUsername(),
                    form.getEmail(),
                    form.getNewPassword(),
                    form.getNewPasswordConfirm()
            );
            redirectAttributes.addFlashAttribute("message", "비밀번호가 재설정되었습니다. 새 비밀번호로 로그인해 주세요.");
            return "redirect:/auth/login";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("resetPasswordError", e.getMessage());
            redirectAttributes.addFlashAttribute("resetPasswordForm", form);
            return "redirect:/auth/reset-password";
        }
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
