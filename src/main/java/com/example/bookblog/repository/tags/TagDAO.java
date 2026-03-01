package com.example.bookblog.repository.tags;

import com.example.bookblog.domain.tags.dto.TagSuggestionDTO;
import com.example.bookblog.domain.tags.mapper.TagMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TagDAO {

    private final TagMapper tagMapper;

    public TagDAO(TagMapper tagMapper) {
        this.tagMapper = tagMapper;
    }

    public void upsertTag(String name, String slug) {
        tagMapper.upsertTag(name, slug);
    }

    public Long findTagIdBySlug(String slug) {
        return tagMapper.findTagIdBySlug(slug);
    }

    public void deletePostTags(Long postId) {
        tagMapper.deletePostTags(postId);
    }

    public void insertPostTag(Long postId, Long tagId) {
        tagMapper.insertPostTag(postId, tagId);
    }

    public void deleteBookTags(Long bookId) {
        tagMapper.deleteBookTags(bookId);
    }

    public void insertBookTag(Long bookId, Long tagId) {
        tagMapper.insertBookTag(bookId, tagId);
    }

    public List<String> findTagNamesByPostId(Long postId) {
        return tagMapper.findTagNamesByPostId(postId);
    }

    public List<String> findTagNamesByBookId(Long bookId) {
        return tagMapper.findTagNamesByBookId(bookId);
    }

    public List<TagSuggestionDTO> findTagSuggestions(String keyword, int limit) {
        return tagMapper.findTagSuggestions(keyword, limit);
    }
}
