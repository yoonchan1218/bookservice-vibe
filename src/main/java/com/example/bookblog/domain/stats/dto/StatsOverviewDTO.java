package com.example.bookblog.domain.stats.dto;

import java.util.ArrayList;
import java.util.List;

public class StatsOverviewDTO {

    private Integer year;
    private Long totalCompletedBooks;
    private Integer challengeTargetBooks;
    private Double challengeProgressRate;
    private Long activeReadingDays;
    private Long currentStreakDays;
    private Long bestStreakDays;
    private List<MonthlyReadingStatDTO> monthlyReadings = new ArrayList<>();
    private List<CategoryRatioDTO> categoryRatios = new ArrayList<>();

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Long getTotalCompletedBooks() {
        return totalCompletedBooks;
    }

    public void setTotalCompletedBooks(Long totalCompletedBooks) {
        this.totalCompletedBooks = totalCompletedBooks;
    }

    public Integer getChallengeTargetBooks() {
        return challengeTargetBooks;
    }

    public void setChallengeTargetBooks(Integer challengeTargetBooks) {
        this.challengeTargetBooks = challengeTargetBooks;
    }

    public Double getChallengeProgressRate() {
        return challengeProgressRate;
    }

    public void setChallengeProgressRate(Double challengeProgressRate) {
        this.challengeProgressRate = challengeProgressRate;
    }

    public Long getActiveReadingDays() {
        return activeReadingDays;
    }

    public void setActiveReadingDays(Long activeReadingDays) {
        this.activeReadingDays = activeReadingDays;
    }

    public Long getCurrentStreakDays() {
        return currentStreakDays;
    }

    public void setCurrentStreakDays(Long currentStreakDays) {
        this.currentStreakDays = currentStreakDays;
    }

    public Long getBestStreakDays() {
        return bestStreakDays;
    }

    public void setBestStreakDays(Long bestStreakDays) {
        this.bestStreakDays = bestStreakDays;
    }

    public List<MonthlyReadingStatDTO> getMonthlyReadings() {
        return monthlyReadings;
    }

    public void setMonthlyReadings(List<MonthlyReadingStatDTO> monthlyReadings) {
        this.monthlyReadings = monthlyReadings;
    }

    public List<CategoryRatioDTO> getCategoryRatios() {
        return categoryRatios;
    }

    public void setCategoryRatios(List<CategoryRatioDTO> categoryRatios) {
        this.categoryRatios = categoryRatios;
    }
}
