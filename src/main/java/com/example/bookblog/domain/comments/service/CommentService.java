package com.example.bookblog.domain.comments.service;

import com.example.bookblog.domain.comments.dto.CommentCreateForm;
import com.example.bookblog.domain.comments.dto.CommentDTO;

import java.util.List;

public interface CommentService {

    Long create(CommentCreateForm form);

    List<CommentDTO> getByPostId(Long postId);
}
