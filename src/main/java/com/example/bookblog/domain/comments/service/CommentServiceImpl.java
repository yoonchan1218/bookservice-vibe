package com.example.bookblog.domain.comments.service;

import com.example.bookblog.domain.comments.dto.CommentCreateForm;
import com.example.bookblog.domain.comments.dto.CommentDTO;
import com.example.bookblog.domain.comments.converter.CommentConverter;
import com.example.bookblog.domain.comments.model.Comment;
import com.example.bookblog.repository.comments.CommentDAO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentDAO commentDAO;
    private final CommentConverter commentConverter;

    public CommentServiceImpl(CommentDAO commentDAO, CommentConverter commentConverter) {
        this.commentDAO = commentDAO;
        this.commentConverter = commentConverter;
    }

    @Override
    public Long create(CommentCreateForm form) {
        Comment comment = commentConverter.toComment(form);
        commentDAO.save(comment);
        return comment.getId();
    }

    @Override
    public List<CommentDTO> getByPostId(Long postId) {
        return commentDAO.findByPostId(postId).stream()
                .map(commentConverter::toCommentDTO)
                .toList();
    }
}
