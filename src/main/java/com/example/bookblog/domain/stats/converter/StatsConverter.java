package com.example.bookblog.domain.stats.converter;

import com.example.bookblog.domain.stats.dto.CalendarActivityDTO;
import com.example.bookblog.domain.stats.dto.CategoryRatioDTO;
import com.example.bookblog.domain.stats.dto.MonthlyReadingStatDTO;
import com.example.bookblog.domain.stats.vo.CalendarActivityVO;
import com.example.bookblog.domain.stats.vo.CategoryCountVO;
import com.example.bookblog.domain.stats.vo.MonthlyReadingVO;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class StatsConverter {

    public int normalizeYear(Integer year) {
        int currentYear = LocalDate.now().getYear();
        if (year == null) {
            return currentYear;
        }
        if (year < 2000 || year > 2100) {
            return currentYear;
        }
        return year;
    }

    public int normalizeMonth(Integer month) {
        int currentMonth = LocalDate.now().getMonthValue();
        if (month == null) {
            return currentMonth;
        }
        if (month < 1 || month > 12) {
            return currentMonth;
        }
        return month;
    }

    public List<MonthlyReadingStatDTO> toMonthlyStats(List<MonthlyReadingVO> rows) {
        long[] monthlyCounts = new long[13];
        if (rows != null) {
            for (MonthlyReadingVO row : rows) {
                if (row == null || row.getMonth() == null) {
                    continue;
                }
                int month = row.getMonth();
                if (month < 1 || month > 12) {
                    continue;
                }
                monthlyCounts[month] = row.getCompletedBooks() == null ? 0L : row.getCompletedBooks();
            }
        }

        List<MonthlyReadingStatDTO> stats = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            MonthlyReadingStatDTO dto = new MonthlyReadingStatDTO();
            dto.setMonth(month);
            dto.setCompletedBooks(monthlyCounts[month]);
            stats.add(dto);
        }
        return stats;
    }

    public List<CategoryRatioDTO> toCategoryRatios(List<CategoryCountVO> rows, long totalCompletedBooks) {
        List<CategoryRatioDTO> ratios = new ArrayList<>();
        if (rows == null || rows.isEmpty()) {
            return ratios;
        }

        for (CategoryCountVO row : rows) {
            if (row == null) {
                continue;
            }
            long count = row.getCompletedBooks() == null ? 0L : row.getCompletedBooks();
            CategoryRatioDTO dto = new CategoryRatioDTO();
            dto.setCategory(row.getCategory());
            dto.setCompletedBooks(count);
            dto.setRatio(totalCompletedBooks <= 0 ? 0.0 : roundToOneDecimal((count * 100.0) / totalCompletedBooks));
            ratios.add(dto);
        }
        return ratios;
    }

    public CalendarActivityDTO toCalendarActivityDTO(CalendarActivityVO vo) {
        CalendarActivityDTO dto = new CalendarActivityDTO();
        if (vo == null || vo.getSessionDate() == null) {
            return dto;
        }
        dto.setDate(vo.getSessionDate().toString());
        dto.setDay(vo.getSessionDate().getDayOfMonth());
        dto.setSessionCount(vo.getSessionCount() == null ? 0L : vo.getSessionCount());
        dto.setTotalPages(vo.getTotalPages() == null ? 0 : vo.getTotalPages());
        dto.setTotalMinutes(vo.getTotalMinutes() == null ? 0 : vo.getTotalMinutes());
        return dto;
    }

    public double roundToOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
