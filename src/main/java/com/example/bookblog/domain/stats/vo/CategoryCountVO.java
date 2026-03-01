package com.example.bookblog.domain.stats.vo;

public class CategoryCountVO {

    private String category;
    private Long completedBooks;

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
}
