package com.example.bookblog.domain.home.service;

import com.example.bookblog.domain.home.dto.HomeOverviewDTO;

public interface HomeService {

    HomeOverviewDTO getHomeOverview(String keyword, int latestLimit, int popularLimit);
}
