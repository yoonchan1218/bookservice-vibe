package com.example.bookblog.domain.books.enums;

public enum BookReadingStatus {
    WANT_TO_READ,
    READING,
    COMPLETED,
    PAUSED;

    public static BookReadingStatus from(String value) {
        if (value == null || value.isBlank()) {
            return WANT_TO_READ;
        }
        for (BookReadingStatus status : values()) {
            if (status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        return WANT_TO_READ;
    }
}
