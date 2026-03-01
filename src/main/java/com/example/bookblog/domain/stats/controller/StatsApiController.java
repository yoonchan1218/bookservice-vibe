package com.example.bookblog.domain.stats.controller;

import com.example.bookblog.domain.stats.dto.CalendarActivityDTO;
import com.example.bookblog.domain.stats.dto.StatsOverviewDTO;
import com.example.bookblog.domain.stats.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
public class StatsApiController {

    private final StatsService statsService;

    public StatsApiController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping
    public StatsOverviewDTO overview(@RequestParam(required = false) Integer year) {
        return statsService.getOverview(year);
    }

    @GetMapping("/calendar")
    public List<CalendarActivityDTO> calendar(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month
    ) {
        return statsService.getCalendar(year, month);
    }
}
