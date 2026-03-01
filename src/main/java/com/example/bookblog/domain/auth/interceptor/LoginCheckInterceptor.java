package com.example.bookblog.domain.auth.interceptor;

import com.example.bookblog.domain.auth.AuthSessionConst;
import com.example.bookblog.domain.auth.enums.UserRole;
import com.example.bookblog.domain.auth.model.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class LoginCheckInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestUri = request.getRequestURI();
        HttpSession session = request.getSession(false);
        if (session == null) {
            return redirectLogin(request, response, requestUri);
        }

        Object loginUser = session.getAttribute(AuthSessionConst.LOGIN_USER);
        if (!(loginUser instanceof SessionUser sessionUser)) {
            return redirectLogin(request, response, requestUri);
        }

        if (isAllowedByRole(requestUri, sessionUser.getRole())) {
            return true;
        }

        response.sendRedirect("/error/403?from=" + URLEncoder.encode(requestUri, StandardCharsets.UTF_8));
        return false;
    }

    private boolean redirectLogin(
            HttpServletRequest request,
            HttpServletResponse response,
            String requestUri
    ) throws Exception {
        String query = request.getQueryString();
        String target = query == null ? requestUri : requestUri + "?" + query;
        String encodedTarget = URLEncoder.encode(target, StandardCharsets.UTF_8);
        response.sendRedirect("/auth/login?redirectTo=" + encodedTarget);
        return false;
    }

    private boolean isAllowedByRole(String requestUri, UserRole role) {
        boolean isAdmin = role == UserRole.ADMIN;
        boolean isEditor = role == UserRole.EDITOR;

        if (requestUri.startsWith("/admin/books")) {
            return isAdmin;
        }
        if (requestUri.startsWith("/admin/posts")) {
            return isAdmin || isEditor;
        }
        if (requestUri.startsWith("/admin/")) {
            return isAdmin;
        }
        return true;
    }
}
