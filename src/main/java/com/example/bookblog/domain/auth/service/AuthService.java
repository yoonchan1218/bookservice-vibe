package com.example.bookblog.domain.auth.service;

import com.example.bookblog.domain.auth.dto.LoginForm;
import com.example.bookblog.domain.auth.dto.SignupForm;
import com.example.bookblog.domain.auth.model.SessionUser;

import java.util.Optional;

public interface AuthService {

    Long signup(SignupForm form);

    Optional<SessionUser> login(LoginForm form);

    boolean isUsernameAvailable(String username);

    boolean isEmailAvailable(String email);

    Optional<String> findUsernameByEmail(String email);

    void resetPassword(
            String username,
            String email,
            String newPassword,
            String newPasswordConfirm
    );
}
