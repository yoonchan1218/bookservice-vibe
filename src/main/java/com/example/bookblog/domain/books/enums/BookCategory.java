package com.example.bookblog.domain.books.enums;

public enum BookCategory {
    DEVELOPMENT,
    CS,
    BIOTECH,
    ESSAY,
    OTHER;

    public static BookCategory from(String value) {
        if (value == null || value.isBlank()) {
            return OTHER;
        }
        for (BookCategory category : values()) {
            if (category.name().equalsIgnoreCase(value)) {
                return category;
            }
        }
        return OTHER;
    }
}
