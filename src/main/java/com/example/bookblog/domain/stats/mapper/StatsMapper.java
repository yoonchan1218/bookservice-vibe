package com.example.bookblog.domain.stats.mapper;

import com.example.bookblog.domain.stats.vo.CalendarActivityVO;
import com.example.bookblog.domain.stats.vo.CategoryCountVO;
import com.example.bookblog.domain.stats.vo.MonthlyReadingVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface StatsMapper {

    List<MonthlyReadingVO> findMonthlyCompletedBooks(@Param("year") int year);

    List<CategoryCountVO> findCategoryCompletedBooks(@Param("year") int year);

    Long countCompletedBooks(@Param("year") int year);

    Integer findChallengeTargetBooks(
            @Param("userId") Long userId,
            @Param("year") int year
    );

    Long countActiveReadingDays(
            @Param("userId") Long userId,
            @Param("year") int year
    );

    List<LocalDate> findDistinctSessionDates(@Param("userId") Long userId);

    List<CalendarActivityVO> findCalendarActivities(
            @Param("userId") Long userId,
            @Param("year") int year,
            @Param("month") int month
    );
}
