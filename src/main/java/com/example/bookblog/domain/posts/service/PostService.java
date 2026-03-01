package com.example.bookblog.domain.posts.service;

import com.example.bookblog.common.model.PagedResult;
import com.example.bookblog.domain.posts.dto.PostDTO;
import com.example.bookblog.domain.posts.dto.PostCreateForm;

import java.util.List;
import java.util.Optional;

public interface PostService {

    Long create(PostCreateForm form);

    PagedResult<PostDTO> getPublishedPosts(String keyword, String type, String tag, String year, int page, int size, String sort);

    Optional<PostDTO> getPublishedPostBySlug(String slug, boolean increaseViewCount);

    List<PostDTO> getLatestPosts(int limit);

    List<PostDTO> getPopularPosts(int limit);

    List<PostDTO> getPostsByBook(Long bookId, Long excludePostId, int limit);
}
