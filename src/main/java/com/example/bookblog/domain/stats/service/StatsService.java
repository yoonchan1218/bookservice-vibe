package com.example.bookblog.domain.stats.service;

import com.example.bookblog.domain.stats.dto.CalendarActivityDTO;
import com.example.bookblog.domain.stats.dto.StatsOverviewDTO;

import java.util.List;

public interface StatsService {

    StatsOverviewDTO getOverview(Integer year);

    List<CalendarActivityDTO> getCalendar(Integer year, Integer month);
}
