package com.example.bookblog.domain.tags.service;

import com.example.bookblog.common.util.SlugUtils;
import com.example.bookblog.domain.tags.dto.TagSuggestionDTO;
import com.example.bookblog.repository.tags.TagDAO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TagServiceImpl implements TagService {

    private static final int MAX_TAGS = 20;
    private static final int MAX_TAG_LENGTH = 80;

    private final TagDAO tagDAO;

    public TagServiceImpl(TagDAO tagDAO) {
        this.tagDAO = tagDAO;
    }

    @Override
    @Transactional
    public void replacePostTags(Long postId, String rawTags) {
        tagDAO.deletePostTags(postId);
        List<TagEntry> tags = parseTagEntries(rawTags);
        for (TagEntry entry : tags) {
            tagDAO.upsertTag(entry.name(), entry.slug());
            Long tagId = tagDAO.findTagIdBySlug(entry.slug());
            if (tagId != null) {
                tagDAO.insertPostTag(postId, tagId);
            }
        }
    }

    @Override
    @Transactional
    public void replaceBookTags(Long bookId, String rawTags) {
        tagDAO.deleteBookTags(bookId);
        List<TagEntry> tags = parseTagEntries(rawTags);
        for (TagEntry entry : tags) {
            tagDAO.upsertTag(entry.name(), entry.slug());
            Long tagId = tagDAO.findTagIdBySlug(entry.slug());
            if (tagId != null) {
                tagDAO.insertBookTag(bookId, tagId);
            }
        }
    }

    @Override
    public List<String> getPostTags(Long postId) {
        return new ArrayList<>(tagDAO.findTagNamesByPostId(postId));
    }

    @Override
    public List<String> getBookTags(Long bookId) {
        return new ArrayList<>(tagDAO.findTagNamesByBookId(bookId));
    }

    @Override
    public String normalizeTagFilter(String tag) {
        List<String> normalized = normalizeTagFilters(tag);
        if (normalized.isEmpty()) {
            return "all";
        }
        return normalized.get(0);
    }

    @Override
    public List<String> normalizeTagFilters(String rawTagFilter) {
        return parseTagEntries(rawTagFilter).stream()
                .map(TagEntry::slug)
                .collect(Collectors.toList());
    }

    @Override
    public String toTagFilterValue(List<String> normalizedTags) {
        if (normalizedTags == null || normalizedTags.isEmpty()) {
            return "all";
        }
        return String.join(",", normalizedTags);
    }

    @Override
    public List<TagSuggestionDTO> getTagSuggestions(String keyword, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 20);
        String normalizedKeyword = normalizeKeyword(keyword);
        return tagDAO.findTagSuggestions(normalizedKeyword, safeLimit);
    }

    private List<TagEntry> parseTagEntries(String rawTags) {
        if (rawTags == null || rawTags.isBlank()) {
            return List.of();
        }
        String[] parts = rawTags.split("[,，]");
        Map<String, String> unique = new LinkedHashMap<>();
        for (String part : parts) {
            String name = normalizeName(part);
            if (name.isBlank()) {
                continue;
            }
            String slug = SlugUtils.toSlug(name);
            if (slug.isBlank()) {
                continue;
            }
            unique.putIfAbsent(slug, name);
            if (unique.size() >= MAX_TAGS) {
                break;
            }
        }

        return unique.entrySet().stream()
                .map(entry -> new TagEntry(entry.getKey(), entry.getValue()))
                .toList();
    }

    private String normalizeName(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.startsWith("#")) {
            trimmed = trimmed.substring(1).trim();
        }
        if (trimmed.length() <= MAX_TAG_LENGTH) {
            return trimmed;
        }
        return trimmed.substring(0, MAX_TAG_LENGTH);
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null) {
            return "";
        }
        String normalized = keyword.trim();
        if (normalized.startsWith("#")) {
            normalized = normalized.substring(1).trim();
        }
        if (normalized.length() <= MAX_TAG_LENGTH) {
            return normalized;
        }
        return normalized.substring(0, MAX_TAG_LENGTH);
    }

    private record TagEntry(String slug, String name) {
    }
}
