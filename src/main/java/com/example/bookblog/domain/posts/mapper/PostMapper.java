package com.example.bookblog.domain.posts.mapper;

import com.example.bookblog.domain.posts.vo.PostVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface PostMapper {

    int insert(PostVO postVO);

    List<PostVO> findPublishedPosts(
            @Param("keyword") String keyword,
            @Param("type") String type,
            @Param("tags") List<String> tags,
            @Param("tagCount") int tagCount,
            @Param("year") String year,
            @Param("sort") String sort,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    long countPublishedPosts(
            @Param("keyword") String keyword,
            @Param("type") String type,
            @Param("tags") List<String> tags,
            @Param("tagCount") int tagCount,
            @Param("year") String year
    );

    Optional<PostVO> findPublishedPostBySlug(@Param("slug") String slug);

    int incrementViewCount(@Param("id") Long id);

    List<PostVO> findLatestPublishedPosts(@Param("limit") int limit);

    List<PostVO> findPopularPublishedPosts(@Param("limit") int limit);

    List<PostVO> findByBookId(
            @Param("bookId") Long bookId,
            @Param("excludePostId") Long excludePostId,
            @Param("limit") int limit
    );
}
