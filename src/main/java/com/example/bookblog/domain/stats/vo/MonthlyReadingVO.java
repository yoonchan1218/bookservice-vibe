package com.example.bookblog.domain.stats.vo;

public class MonthlyReadingVO {

    private Integer month;
    private Long completedBooks;

    public Integer getMonth() {
        return month;
    }

    public void setMonth(Integer month) {
        this.month = month;
    }

    public Long getCompletedBooks() {
        return completedBooks;
    }

    public void setCompletedBooks(Long completedBooks) {
        this.completedBooks = completedBooks;
    }
}
