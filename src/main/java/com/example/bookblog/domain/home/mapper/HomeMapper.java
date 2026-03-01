package com.example.bookblog.domain.home.mapper;

import com.example.bookblog.domain.home.vo.HomePostVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface HomeMapper {

    List<HomePostVO> selectLatestPosts(
            @Param("keyword") String keyword,
            @Param("limit") int limit
    );

    List<HomePostVO> selectPopularPosts(
            @Param("keyword") String keyword,
            @Param("limit") int limit
    );
}
