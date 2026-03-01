package com.example.bookblog.domain.posts.enums;

public enum PostStatus {
    DRAFT,
    PUBLISHED;

    public static PostStatus from(String value) {
        if (value == null || value.isBlank()) {
            return DRAFT;
        }
        for (PostStatus status : values()) {
            if (status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        return DRAFT;
    }
}
