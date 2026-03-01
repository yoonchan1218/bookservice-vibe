package com.example.bookblog.domain.comments.controller;

import com.example.bookblog.domain.comments.dto.CommentCreateForm;
import com.example.bookblog.domain.comments.dto.CommentCreateRequestDTO;
import com.example.bookblog.domain.comments.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/comments")
public class CommentApiController {

    private final CommentService commentService;

    public CommentApiController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> create(@RequestBody CommentCreateRequestDTO requestDTO) {
        if (requestDTO.getPostId() == null || requestDTO.getPostId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "유효한 글 ID가 필요합니다.");
        }
        if (requestDTO.getWriterName() == null || requestDTO.getWriterName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "작성자 이름을 입력해 주세요.");
        }
        if (requestDTO.getContent() == null || requestDTO.getContent().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "댓글 내용을 입력해 주세요.");
        }

        CommentCreateForm form = new CommentCreateForm();
        form.setPostId(requestDTO.getPostId());
        form.setWriterName(requestDTO.getWriterName());
        form.setContent(requestDTO.getContent());
        form.setRedirectSlug("");

        Long id = commentService.create(form);
        return Map.of("id", id, "message", "댓글이 등록되었습니다.");
    }
}
