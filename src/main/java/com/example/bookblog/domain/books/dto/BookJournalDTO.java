package com.example.bookblog.domain.books.dto;

import java.time.LocalDateTime;

public class BookJournalDTO {

    private Long bookId;
    private String selectionReason;
    private String keyPoints;
    private String impressivePart;
    private String practicalApplied;
    private String recommendedFor;
    private String drawbacks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getSelectionReason() {
        return selectionReason;
    }

    public void setSelectionReason(String selectionReason) {
        this.selectionReason = selectionReason;
    }

    public String getKeyPoints() {
        return keyPoints;
    }

    public void setKeyPoints(String keyPoints) {
        this.keyPoints = keyPoints;
    }

    public String getImpressivePart() {
        return impressivePart;
    }

    public void setImpressivePart(String impressivePart) {
        this.impressivePart = impressivePart;
    }

    public String getPracticalApplied() {
        return practicalApplied;
    }

    public void setPracticalApplied(String practicalApplied) {
        this.practicalApplied = practicalApplied;
    }

    public String getRecommendedFor() {
        return recommendedFor;
    }

    public void setRecommendedFor(String recommendedFor) {
        this.recommendedFor = recommendedFor;
    }

    public String getDrawbacks() {
        return drawbacks;
    }

    public void setDrawbacks(String drawbacks) {
        this.drawbacks = drawbacks;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
