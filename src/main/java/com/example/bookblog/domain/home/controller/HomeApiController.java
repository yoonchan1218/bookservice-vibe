package com.example.bookblog.domain.home.controller;

import com.example.bookblog.domain.home.dto.HomeOverviewDTO;
import com.example.bookblog.domain.home.service.HomeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/home")
public class HomeApiController {

    private final HomeService homeService;

    public HomeApiController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping("/overview")
    public HomeOverviewDTO overview(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "6") int latestLimit,
            @RequestParam(defaultValue = "6") int popularLimit
    ) {
        return homeService.getHomeOverview(keyword, latestLimit, popularLimit);
    }
}
