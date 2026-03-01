package com.example.bookblog.domain.posts.controller;

import com.example.bookblog.common.exception.PostNotFoundException;
import com.example.bookblog.common.model.PagedResult;
import com.example.bookblog.domain.comments.service.CommentService;
import com.example.bookblog.domain.posts.dto.PostDTO;
import com.example.bookblog.domain.posts.dto.PostDetailResponseDTO;
import com.example.bookblog.domain.posts.dto.PostPageDTO;
import com.example.bookblog.domain.posts.converter.PostConverter;
import com.example.bookblog.domain.posts.service.PostService;
import com.example.bookblog.domain.tags.service.TagService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/posts")
public class PostApiController {

    private final PostService postService;
    private final CommentService commentService;
    private final PostConverter postConverter;
    private final TagService tagService;

    public PostApiController(
            PostService postService,
            CommentService commentService,
            PostConverter postConverter,
            TagService tagService
    ) {
        this.postService = postService;
        this.commentService = commentService;
        this.postConverter = postConverter;
        this.tagService = tagService;
    }

    @GetMapping
    public PostPageDTO list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String year,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "latest") String sort
    ) {
        PagedResult<PostDTO> paged = postService.getPublishedPosts(keyword, type, tag, year, page, size, sort);

        PostPageDTO postPageDTO = new PostPageDTO();
        postPageDTO.setItems(paged.getItems());
        postPageDTO.setPage(paged.getPage());
        postPageDTO.setSize(paged.getSize());
        postPageDTO.setTotalItems(paged.getTotalCount());
        postPageDTO.setTotalPages(paged.getTotalPages());
        postPageDTO.setHasPrev(paged.isHasPrev());
        postPageDTO.setHasNext(paged.isHasNext());
        postPageDTO.setKeyword(keyword == null ? "" : keyword);
        postPageDTO.setType(type == null ? "all" : postConverter.normalizeTypeFilter(type));
        postPageDTO.setTag(tagService.toTagFilterValue(tagService.normalizeTagFilters(tag)));
        postPageDTO.setYear(postConverter.normalizeYearFilter(year));
        postPageDTO.setSort(postConverter.resolveSort(keyword, sort));
        return postPageDTO;
    }

    @GetMapping("/{slug}")
    public PostDetailResponseDTO detail(@PathVariable String slug) {
        PostDTO post = postService.getPublishedPostBySlug(slug, true)
                .orElseThrow(() -> new PostNotFoundException("해당 리뷰를 찾을 수 없습니다."));

        PostDetailResponseDTO response = new PostDetailResponseDTO();
        response.setPost(post);
        response.setRelatedPosts(postService.getPostsByBook(post.getBookId(), post.getId(), 3));
        response.setComments(commentService.getByPostId(post.getId()));
        return response;
    }
}
