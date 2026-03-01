package com.example.bookblog.domain.home.converter;

import com.example.bookblog.domain.home.dto.HomePostDTO;
import com.example.bookblog.domain.home.vo.HomePostVO;
import org.springframework.stereotype.Component;

@Component
public class HomeConverter {

    public HomePostDTO toHomePostDTO(HomePostVO homePostVO) {
        HomePostDTO homePostDTO = new HomePostDTO();
        homePostDTO.setId(homePostVO.getId());
        homePostDTO.setSlug(homePostVO.getSlug());
        homePostDTO.setTitle(homePostVO.getTitle());
        homePostDTO.setSummary(homePostVO.getSummary());
        homePostDTO.setBookTitle(homePostVO.getBookTitle());
        homePostDTO.setBookAuthor(homePostVO.getBookAuthor());
        homePostDTO.setBookCoverImageUrl(homePostVO.getBookCoverImageUrl());
        homePostDTO.setViewCount(homePostVO.getViewCount());
        homePostDTO.setRating(homePostVO.getRating());
        homePostDTO.setPublishedAt(homePostVO.getPublishedAt());
        return homePostDTO;
    }
}
