package com.example.bookblog.domain.books.dto;

public class BookJournalSaveRequestDTO {

    private String selectionReason;
    private String keyPoints;
    private String impressivePart;
    private String practicalApplied;
    private String recommendedFor;
    private String drawbacks;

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
}
