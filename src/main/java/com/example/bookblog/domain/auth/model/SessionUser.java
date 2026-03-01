package com.example.bookblog.domain.auth.model;

import com.example.bookblog.domain.auth.enums.UserRole;

public class SessionUser {

    private Long id;
    private String username;
    private String nickname;
    private UserRole role;

    public SessionUser() {
    }

    public SessionUser(Long id, String username, String nickname, UserRole role) {
        this.id = id;
        this.username = username;
        this.nickname = nickname;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }
}
