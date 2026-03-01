package com.example.bookblog.domain.auth.dto;

public class AvailabilityCheckResponse {

    private final boolean available;
    private final String message;

    public AvailabilityCheckResponse(boolean available, String message) {
        this.available = available;
        this.message = message;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getMessage() {
        return message;
    }
}

