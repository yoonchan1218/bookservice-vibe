package com.example.bookblog.domain.posts.enums;

public enum PostType {
    REVIEW,
    READING_NOTE,
    STUDY_NOTE,
    PROJECT_REVIEW;

    public static PostType from(String value) {
        if (value == null || value.isBlank()) {
            return REVIEW;
        }
        for (PostType type : values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        return REVIEW;
    }
}
