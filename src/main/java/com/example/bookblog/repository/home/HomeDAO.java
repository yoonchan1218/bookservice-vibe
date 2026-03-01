package com.example.bookblog.repository.home;

import com.example.bookblog.domain.home.mapper.HomeMapper;
import com.example.bookblog.domain.home.vo.HomePostVO;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class HomeDAO {

    private final HomeMapper homeMapper;

    public HomeDAO(HomeMapper homeMapper) {
        this.homeMapper = homeMapper;
    }

    public List<HomePostVO> findLatestPosts(String keyword, int limit) {
        return homeMapper.selectLatestPosts(keyword, limit);
    }

    public List<HomePostVO> findPopularPosts(String keyword, int limit) {
        return homeMapper.selectPopularPosts(keyword, limit);
    }
}
