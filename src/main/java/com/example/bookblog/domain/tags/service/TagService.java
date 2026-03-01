package com.example.bookblog.domain.tags.service;

import com.example.bookblog.domain.tags.dto.TagSuggestionDTO;

import java.util.List;

public interface TagService {

    void replacePostTags(Long postId, String rawTags);

    void replaceBookTags(Long bookId, String rawTags);

    List<String> getPostTags(Long postId);

    List<String> getBookTags(Long bookId);

    String normalizeTagFilter(String tag);

    List<String> normalizeTagFilters(String rawTagFilter);

    String toTagFilterValue(List<String> normalizedTags);

    List<TagSuggestionDTO> getTagSuggestions(String keyword, int limit);
}
