package com.example.bookblog.repository.posts;

import com.example.bookblog.domain.posts.mapper.PostMapper;
import com.example.bookblog.domain.posts.vo.PostVO;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PostDAO {

    private final PostMapper postMapper;

    public PostDAO(PostMapper postMapper) {
        this.postMapper = postMapper;
    }

    public void save(PostVO postVO) {
        postMapper.insert(postVO);
    }

    public List<PostVO> findPublishedPosts(String keyword, String type, List<String> tags, String year, String sort, int limit, int offset) {
        int tagCount = tags == null ? 0 : tags.size();
        return postMapper.findPublishedPosts(keyword, type, tags, tagCount, year, sort, limit, offset);
    }

    public long countPublishedPosts(String keyword, String type, List<String> tags, String year) {
        int tagCount = tags == null ? 0 : tags.size();
        return postMapper.countPublishedPosts(keyword, type, tags, tagCount, year);
    }

    public Optional<PostVO> findPublishedPostBySlug(String slug) {
        return postMapper.findPublishedPostBySlug(slug);
    }

    public void incrementViewCount(Long id) {
        postMapper.incrementViewCount(id);
    }

    public List<PostVO> findLatestPublishedPosts(int limit) {
        return postMapper.findLatestPublishedPosts(limit);
    }

    public List<PostVO> findPopularPublishedPosts(int limit) {
        return postMapper.findPopularPublishedPosts(limit);
    }

    public List<PostVO> findByBookId(Long bookId, Long excludePostId, int limit) {
        return postMapper.findByBookId(bookId, excludePostId, limit);
    }
}
