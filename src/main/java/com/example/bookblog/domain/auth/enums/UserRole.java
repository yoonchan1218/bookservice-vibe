package com.example.bookblog.domain.auth.enums;

public enum UserRole {
    ADMIN,
    EDITOR;

    public static UserRole from(String value) {
        if (value == null || value.isBlank()) {
            return EDITOR;
        }
        for (UserRole role : values()) {
            if (role.name().equalsIgnoreCase(value)) {
                return role;
            }
        }
        return EDITOR;
    }
}
