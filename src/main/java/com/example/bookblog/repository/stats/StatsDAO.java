package com.example.bookblog.repository.stats;

import com.example.bookblog.domain.stats.mapper.StatsMapper;
import com.example.bookblog.domain.stats.vo.CalendarActivityVO;
import com.example.bookblog.domain.stats.vo.CategoryCountVO;
import com.example.bookblog.domain.stats.vo.MonthlyReadingVO;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class StatsDAO {

    private final StatsMapper statsMapper;

    public StatsDAO(StatsMapper statsMapper) {
        this.statsMapper = statsMapper;
    }

    public List<MonthlyReadingVO> findMonthlyCompletedBooks(int year) {
        return statsMapper.findMonthlyCompletedBooks(year);
    }

    public List<CategoryCountVO> findCategoryCompletedBooks(int year) {
        return statsMapper.findCategoryCompletedBooks(year);
    }

    public long countCompletedBooks(int year) {
        Long count = statsMapper.countCompletedBooks(year);
        return count == null ? 0L : count;
    }

    public Integer findChallengeTargetBooks(Long userId, int year) {
        return statsMapper.findChallengeTargetBooks(userId, year);
    }

    public long countActiveReadingDays(Long userId, int year) {
        Long count = statsMapper.countActiveReadingDays(userId, year);
        return count == null ? 0L : count;
    }

    public List<LocalDate> findDistinctSessionDates(Long userId) {
        return statsMapper.findDistinctSessionDates(userId);
    }

    public List<CalendarActivityVO> findCalendarActivities(Long userId, int year, int month) {
        return statsMapper.findCalendarActivities(userId, year, month);
    }
}
