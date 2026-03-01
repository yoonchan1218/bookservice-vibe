package com.example.bookblog.domain.stats.dto;

public class CategoryRatioDTO {

    private String category;
    private Long completedBooks;
    private Double ratio;

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Long getCompletedBooks() {
        return completedBooks;
    }

    public void setCompletedBooks(Long completedBooks) {
        this.completedBooks = completedBooks;
    }

    public Double getRatio() {
        return ratio;
    }

    public void setRatio(Double ratio) {
        this.ratio = ratio;
    }
}
