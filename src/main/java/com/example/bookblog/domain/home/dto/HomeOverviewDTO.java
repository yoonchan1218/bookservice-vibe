package com.example.bookblog.domain.home.dto;

import java.util.ArrayList;
import java.util.List;

public class HomeOverviewDTO {

    private List<HomePostDTO> latestPosts = new ArrayList<>();
    private List<HomePostDTO> popularPosts = new ArrayList<>();
    private int latestCount;
    private int popularCount;

    public List<HomePostDTO> getLatestPosts() {
        return latestPosts;
    }

    public void setLatestPosts(List<HomePostDTO> latestPosts) {
        this.latestPosts = latestPosts;
    }

    public List<HomePostDTO> getPopularPosts() {
        return popularPosts;
    }

    public void setPopularPosts(List<HomePostDTO> popularPosts) {
        this.popularPosts = popularPosts;
    }

    public int getLatestCount() {
        return latestCount;
    }

    public void setLatestCount(int latestCount) {
        this.latestCount = latestCount;
    }

    public int getPopularCount() {
        return popularCount;
    }

    public void setPopularCount(int popularCount) {
        this.popularCount = popularCount;
    }
}
