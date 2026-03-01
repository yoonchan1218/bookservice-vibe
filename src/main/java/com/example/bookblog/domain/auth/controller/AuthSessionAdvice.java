package com.example.bookblog.domain.auth.controller;

import com.example.bookblog.domain.auth.AuthSessionConst;
import com.example.bookblog.domain.auth.model.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class AuthSessionAdvice {

    @ModelAttribute("currentUser")
    public SessionUser currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object attribute = session.getAttribute(AuthSessionConst.LOGIN_USER);
        if (attribute instanceof SessionUser sessionUser) {
            return sessionUser;
        }
        return null;
    }
}
