package com.example.bookblog.domain.posts.converter;

import com.example.bookblog.common.util.SlugUtils;
import com.example.bookblog.domain.posts.dto.PostCreateForm;
import com.example.bookblog.domain.posts.dto.PostDTO;
import com.example.bookblog.domain.posts.dto.PostPageDTO;
import com.example.bookblog.domain.posts.enums.PostStatus;
import com.example.bookblog.domain.posts.enums.PostType;
import com.example.bookblog.domain.posts.vo.PostVO;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class PostConverter {

    public PostVO toPostVO(PostCreateForm postCreateForm) {
        PostVO postVO = new PostVO();
        postVO.setBookId(postCreateForm.getBookId());
        postVO.setAuthorId(1L);
        postVO.setCategoryId(null);
        postVO.setTitle(trim(postCreateForm.getTitle()));
        postVO.setSlug(buildSlug(postCreateForm.getSlug(), postCreateForm.getTitle()));
        postVO.setSummary(trim(postCreateForm.getSummary()));
        postVO.setContent(trim(postCreateForm.getContent()));
        postVO.setPostType(normalizeType(postCreateForm.getPostType()));
        PostStatus status = normalizeStatus(postCreateForm.getStatus());
        postVO.setStatus(status);
        postVO.setRating(postCreateForm.getRating());
        postVO.setPublishedAt(status == PostStatus.PUBLISHED ? LocalDateTime.now() : null);
        return postVO;
    }

    public PostDTO toPostDTO(PostVO postVO) {
        PostDTO postDTO = new PostDTO();
        postDTO.setId(postVO.getId());
        postDTO.setBookId(postVO.getBookId());
        postDTO.setAuthorId(postVO.getAuthorId());
        postDTO.setCategoryId(postVO.getCategoryId());
        postDTO.setTitle(postVO.getTitle());
        postDTO.setSlug(postVO.getSlug());
        postDTO.setSummary(postVO.getSummary());
        postDTO.setContent(postVO.getContent());
        postDTO.setPostType(postVO.getPostType());
        postDTO.setStatus(postVO.getStatus());
        postDTO.setRating(postVO.getRating());
        postDTO.setRelevanceScore(postVO.getRelevanceScore());
        postDTO.setViewCount(postVO.getViewCount());
        postDTO.setPublishedAt(postVO.getPublishedAt());
        postDTO.setCreatedAt(postVO.getCreatedAt());
        postDTO.setUpdatedAt(postVO.getUpdatedAt());
        postDTO.setBookTitle(postVO.getBookTitle());
        postDTO.setBookAuthor(postVO.getBookAuthor());
        postDTO.setBookCoverImageUrl(postVO.getBookCoverImageUrl());
        return postDTO;
    }

    public PostPageDTO toPostPageDTO(
            List<PostDTO> items,
            int page,
            int size,
            long totalItems,
            String keyword,
            String type,
            String tag,
            String year,
            String sort
    ) {
        PostPageDTO postPageDTO = new PostPageDTO();
        postPageDTO.setItems(items);
        postPageDTO.setPage(page);
        postPageDTO.setSize(size);
        postPageDTO.setTotalItems(totalItems);
        int totalPages = (int) Math.ceil(totalItems / (double) size);
        postPageDTO.setTotalPages(Math.max(totalPages, 1));
        postPageDTO.setHasPrev(page > 1);
        postPageDTO.setHasNext(page < postPageDTO.getTotalPages());
        postPageDTO.setKeyword(keyword == null ? "" : keyword);
        postPageDTO.setType(type == null ? "all" : normalizeTypeFilter(type));
        postPageDTO.setTag(tag == null ? "all" : tag);
        postPageDTO.setYear(normalizeYearFilter(year));
        postPageDTO.setSort(resolveSort(keyword, sort));
        return postPageDTO;
    }

    public String normalizeSort(String sort) {
        if ("relevance".equalsIgnoreCase(sort)) {
            return "relevance";
        }
        if ("popular".equalsIgnoreCase(sort)) {
            return "popular";
        }
        if ("rating".equalsIgnoreCase(sort)) {
            return "rating";
        }
        return "latest";
    }

    public String normalizeTypeFilter(String type) {
        if (type == null || type.isBlank() || "all".equalsIgnoreCase(type)) {
            return "all";
        }
        return PostType.from(type).name();
    }

    public String normalizeYearFilter(String year) {
        if (year == null || year.isBlank() || "all".equalsIgnoreCase(year)) {
            return "all";
        }
        String trimmed = year.trim();
        if (!trimmed.matches("\\d{4}")) {
            return "all";
        }
        return trimmed;
    }

    public String resolveSort(String keyword, String sort) {
        String normalizedSort = normalizeSort(sort);
        if (keyword != null && !keyword.isBlank() && "latest".equals(normalizedSort)) {
            return "relevance";
        }
        return normalizedSort;
    }

    private PostStatus normalizeStatus(String status) {
        if ("PUBLISHED".equalsIgnoreCase(status)) {
            return PostStatus.PUBLISHED;
        }
        return PostStatus.DRAFT;
    }

    private PostType normalizeType(String type) {
        return PostType.from(type);
    }

    private String buildSlug(String slug, String title) {
        if (slug != null && !slug.isBlank()) {
            return SlugUtils.toSlug(slug);
        }
        return SlugUtils.toSlug(title);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
