package com.example.bookblog.domain.books.mapper;

import com.example.bookblog.domain.books.vo.BookVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface BookMapper {

    int insert(BookVO bookVO);

    Optional<BookVO> findById(@Param("id") Long id);

    List<BookVO> findRecent(@Param("limit") int limit);

    List<BookVO> findBooks(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("status") String status,
            @Param("tags") List<String> tags,
            @Param("tagCount") int tagCount,
            @Param("year") String year,
            @Param("sort") String sort,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    long countBooks(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("status") String status,
            @Param("tags") List<String> tags,
            @Param("tagCount") int tagCount,
            @Param("year") String year
    );
}
