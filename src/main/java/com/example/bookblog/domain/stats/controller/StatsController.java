package com.example.bookblog.domain.stats.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
public class StatsController {

    @GetMapping("/stats")
    public String index(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            Model model
    ) {
        LocalDate now = LocalDate.now();
        int currentYear = now.getYear();
        int currentMonth = now.getMonthValue();

        int normalizedYear = (year == null || year < 2000 || year > 2100) ? currentYear : year;
        int normalizedMonth = (month == null || month < 1 || month > 12) ? currentMonth : month;

        model.addAttribute("year", normalizedYear);
        model.addAttribute("month", normalizedMonth);
        return "stats/index";
    }
}
