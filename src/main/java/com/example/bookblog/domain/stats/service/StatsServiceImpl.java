package com.example.bookblog.domain.stats.service;

import com.example.bookblog.domain.stats.converter.StatsConverter;
import com.example.bookblog.domain.stats.dto.CalendarActivityDTO;
import com.example.bookblog.domain.stats.dto.StatsOverviewDTO;
import com.example.bookblog.domain.stats.vo.CategoryCountVO;
import com.example.bookblog.domain.stats.vo.MonthlyReadingVO;
import com.example.bookblog.repository.stats.StatsDAO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class StatsServiceImpl implements StatsService {

    private static final long DEFAULT_USER_ID = 1L;
    private static final int DEFAULT_TARGET_BOOKS = 12;

    private final StatsDAO statsDAO;
    private final StatsConverter statsConverter;

    public StatsServiceImpl(StatsDAO statsDAO, StatsConverter statsConverter) {
        this.statsDAO = statsDAO;
        this.statsConverter = statsConverter;
    }

    @Override
    @Transactional(readOnly = true)
    public StatsOverviewDTO getOverview(Integer year) {
        int normalizedYear = statsConverter.normalizeYear(year);

        long totalCompletedBooks = statsDAO.countCompletedBooks(normalizedYear);
        Integer configuredTarget = statsDAO.findChallengeTargetBooks(DEFAULT_USER_ID, normalizedYear);
        int challengeTarget = (configuredTarget == null || configuredTarget <= 0) ? DEFAULT_TARGET_BOOKS : configuredTarget;
        double challengeProgressRate = challengeTarget <= 0
                ? 0.0
                : statsConverter.roundToOneDecimal((totalCompletedBooks * 100.0) / challengeTarget);

        long activeReadingDays = statsDAO.countActiveReadingDays(DEFAULT_USER_ID, normalizedYear);

        List<MonthlyReadingVO> monthlyRows = statsDAO.findMonthlyCompletedBooks(normalizedYear);
        List<CategoryCountVO> categoryRows = statsDAO.findCategoryCompletedBooks(normalizedYear);
        List<LocalDate> sessionDates = statsDAO.findDistinctSessionDates(DEFAULT_USER_ID);

        StreakSummary streakSummary = calculateStreakSummary(sessionDates);

        StatsOverviewDTO dto = new StatsOverviewDTO();
        dto.setYear(normalizedYear);
        dto.setTotalCompletedBooks(totalCompletedBooks);
        dto.setChallengeTargetBooks(challengeTarget);
        dto.setChallengeProgressRate(challengeProgressRate);
        dto.setActiveReadingDays(activeReadingDays);
        dto.setCurrentStreakDays(streakSummary.currentStreakDays());
        dto.setBestStreakDays(streakSummary.bestStreakDays());
        dto.setMonthlyReadings(statsConverter.toMonthlyStats(monthlyRows));
        dto.setCategoryRatios(statsConverter.toCategoryRatios(categoryRows, totalCompletedBooks));
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CalendarActivityDTO> getCalendar(Integer year, Integer month) {
        int normalizedYear = statsConverter.normalizeYear(year);
        int normalizedMonth = statsConverter.normalizeMonth(month);
        return statsDAO.findCalendarActivities(DEFAULT_USER_ID, normalizedYear, normalizedMonth).stream()
                .map(statsConverter::toCalendarActivityDTO)
                .toList();
    }

    private StreakSummary calculateStreakSummary(List<LocalDate> rawDates) {
        if (rawDates == null || rawDates.isEmpty()) {
            return new StreakSummary(0L, 0L);
        }

        List<LocalDate> dates = new ArrayList<>(new HashSet<>(rawDates));
        dates.sort(LocalDate::compareTo);

        long best = 1;
        long run = 1;
        for (int i = 1; i < dates.size(); i++) {
            LocalDate prev = dates.get(i - 1);
            LocalDate current = dates.get(i);
            if (prev.plusDays(1).equals(current)) {
                run++;
            } else {
                run = 1;
            }
            best = Math.max(best, run);
        }

        Set<LocalDate> dateSet = new HashSet<>(dates);
        LocalDate cursor = LocalDate.now();
        if (!dateSet.contains(cursor) && dateSet.contains(cursor.minusDays(1))) {
            cursor = cursor.minusDays(1);
        }

        long currentStreak = 0;
        while (dateSet.contains(cursor)) {
            currentStreak++;
            cursor = cursor.minusDays(1);
        }

        return new StreakSummary(currentStreak, best);
    }

    private record StreakSummary(long currentStreakDays, long bestStreakDays) {
    }
}
