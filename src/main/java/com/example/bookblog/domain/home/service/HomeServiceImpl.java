package com.example.bookblog.domain.home.service;

import com.example.bookblog.domain.home.converter.HomeConverter;
import com.example.bookblog.domain.home.dto.HomeOverviewDTO;
import com.example.bookblog.domain.home.dto.HomePostDTO;
import com.example.bookblog.domain.home.vo.HomePostVO;
import com.example.bookblog.repository.home.HomeDAO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HomeServiceImpl implements HomeService {

    private final HomeDAO homeDAO;
    private final HomeConverter homeConverter;

    public HomeServiceImpl(HomeDAO homeDAO, HomeConverter homeConverter) {
        this.homeDAO = homeDAO;
        this.homeConverter = homeConverter;
    }

    @Override
    public HomeOverviewDTO getHomeOverview(String keyword, int latestLimit, int popularLimit) {
        int safeLatestLimit = Math.max(1, Math.min(latestLimit, 12));
        int safePopularLimit = Math.max(1, Math.min(popularLimit, 12));
        String safeKeyword = keyword == null ? "" : keyword.trim();

        List<HomePostVO> latestVOs = homeDAO.findLatestPosts(safeKeyword, safeLatestLimit);
        List<HomePostVO> popularVOs = homeDAO.findPopularPosts(safeKeyword, safePopularLimit);

        List<HomePostDTO> latestPosts = latestVOs.stream()
                .map(homeConverter::toHomePostDTO)
                .toList();
        List<HomePostDTO> popularPosts = popularVOs.stream()
                .map(homeConverter::toHomePostDTO)
                .toList();

        HomeOverviewDTO homeOverviewDTO = new HomeOverviewDTO();
        homeOverviewDTO.setLatestPosts(latestPosts);
        homeOverviewDTO.setPopularPosts(popularPosts);
        homeOverviewDTO.setLatestCount(latestPosts.size());
        homeOverviewDTO.setPopularCount(popularPosts.size());
        return homeOverviewDTO;
    }
}
