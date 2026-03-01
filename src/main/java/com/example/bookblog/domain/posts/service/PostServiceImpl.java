package com.example.bookblog.domain.posts.service;

import com.example.bookblog.common.model.PagedResult;
import com.example.bookblog.domain.posts.converter.PostConverter;
import com.example.bookblog.domain.posts.dto.PostDTO;
import com.example.bookblog.domain.posts.dto.PostCreateForm;
import com.example.bookblog.domain.tags.service.TagService;
import com.example.bookblog.domain.posts.vo.PostVO;
import com.example.bookblog.repository.posts.PostDAO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PostServiceImpl implements PostService {

    private final PostDAO postDAO;
    private final PostConverter postConverter;
    private final TagService tagService;

    public PostServiceImpl(PostDAO postDAO, PostConverter postConverter, TagService tagService) {
        this.postDAO = postDAO;
        this.postConverter = postConverter;
        this.tagService = tagService;
    }

    @Override
    @Transactional
    public Long create(PostCreateForm form) {
        PostVO postVO = postConverter.toPostVO(form);
        postDAO.save(postVO);
        tagService.replacePostTags(postVO.getId(), form.getTags());
        return postVO.getId();
    }

    @Override
    public PagedResult<PostDTO> getPublishedPosts(String keyword, String type, String tag, String year, int page, int size, String sort) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 50);
        int offset = (safePage - 1) * safeSize;
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        String normalizedSort = postConverter.resolveSort(normalizedKeyword, sort);
        String normalizedType = postConverter.normalizeTypeFilter(type);
        List<String> normalizedTags = tagService.normalizeTagFilters(tag);
        String normalizedYear = postConverter.normalizeYearFilter(year);

        List<PostDTO> items = postDAO.findPublishedPosts(normalizedKeyword, normalizedType, normalizedTags, normalizedYear, normalizedSort, safeSize, offset).stream()
                .map(postConverter::toPostDTO)
                .map(this::appendPostTags)
                .toList();
        long total = postDAO.countPublishedPosts(normalizedKeyword, normalizedType, normalizedTags, normalizedYear);
        return new PagedResult<>(items, safePage, safeSize, total);
    }

    @Override
    public Optional<PostDTO> getPublishedPostBySlug(String slug, boolean increaseViewCount) {
        Optional<PostVO> post = postDAO.findPublishedPostBySlug(slug);
        if (post.isPresent() && increaseViewCount) {
            postDAO.incrementViewCount(post.get().getId());
            post.get().setViewCount(post.get().getViewCount() == null ? 1 : post.get().getViewCount() + 1);
        }
        return post.map(postConverter::toPostDTO).map(this::appendPostTags);
    }

    @Override
    public List<PostDTO> getLatestPosts(int limit) {
        return postDAO.findLatestPublishedPosts(limit).stream()
                .map(postConverter::toPostDTO)
                .map(this::appendPostTags)
                .toList();
    }

    @Override
    public List<PostDTO> getPopularPosts(int limit) {
        return postDAO.findPopularPublishedPosts(limit).stream()
                .map(postConverter::toPostDTO)
                .map(this::appendPostTags)
                .toList();
    }

    @Override
    public List<PostDTO> getPostsByBook(Long bookId, Long excludePostId, int limit) {
        return postDAO.findByBookId(bookId, excludePostId, limit).stream()
                .map(postConverter::toPostDTO)
                .map(this::appendPostTags)
                .toList();
    }

    private PostDTO appendPostTags(PostDTO postDTO) {
        if (postDTO == null || postDTO.getId() == null) {
            return postDTO;
        }
        postDTO.setTags(tagService.getPostTags(postDTO.getId()));
        return postDTO;
    }
}
