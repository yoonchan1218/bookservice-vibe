package com.example.bookblog.domain.auth.controller;

import com.example.bookblog.domain.auth.dto.AvailabilityCheckResponse;
import com.example.bookblog.domain.auth.service.AuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final AuthService authService;

    public AuthApiController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/check-username")
    public AvailabilityCheckResponse checkUsername(
            @RequestParam String username
    ) {
        boolean available = authService.isUsernameAvailable(username);
        String message = available
                ? "사용 가능한 아이디입니다."
                : "이미 사용 중이거나 형식이 올바르지 않은 아이디입니다.";
        return new AvailabilityCheckResponse(available, message);
    }

    @GetMapping("/check-email")
    public AvailabilityCheckResponse checkEmail(
            @RequestParam String email
    ) {
        boolean available = authService.isEmailAvailable(email);
        String message = available
                ? "사용 가능한 이메일입니다."
                : "이미 사용 중이거나 형식이 올바르지 않은 이메일입니다.";
        return new AvailabilityCheckResponse(available, message);
    }
}

