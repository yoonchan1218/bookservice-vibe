package com.example.bookblog.domain.tags.mapper;

import com.example.bookblog.domain.tags.dto.TagSuggestionDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TagMapper {

    int upsertTag(
            @Param("name") String name,
            @Param("slug") String slug
    );

    Long findTagIdBySlug(@Param("slug") String slug);

    int deletePostTags(@Param("postId") Long postId);

    int insertPostTag(
            @Param("postId") Long postId,
            @Param("tagId") Long tagId
    );

    int deleteBookTags(@Param("bookId") Long bookId);

    int insertBookTag(
            @Param("bookId") Long bookId,
            @Param("tagId") Long tagId
    );

    List<String> findTagNamesByPostId(@Param("postId") Long postId);

    List<String> findTagNamesByBookId(@Param("bookId") Long bookId);

    List<TagSuggestionDTO> findTagSuggestions(
            @Param("keyword") String keyword,
            @Param("limit") int limit
    );
}
