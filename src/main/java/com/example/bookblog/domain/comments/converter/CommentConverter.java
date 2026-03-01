package com.example.bookblog.domain.comments.converter;

import com.example.bookblog.domain.comments.dto.CommentCreateForm;
import com.example.bookblog.domain.comments.dto.CommentDTO;
import com.example.bookblog.domain.comments.model.Comment;
import org.springframework.stereotype.Component;

@Component
public class CommentConverter {

    public Comment toComment(CommentCreateForm commentCreateForm) {
        Comment comment = new Comment();
        comment.setPostId(commentCreateForm.getPostId());
        comment.setWriterName(trim(commentCreateForm.getWriterName()));
        comment.setContent(trim(commentCreateForm.getContent()));
        comment.setDeleted(false);
        return comment;
    }

    public CommentDTO toCommentDTO(Comment comment) {
        CommentDTO commentDTO = new CommentDTO();
        commentDTO.setId(comment.getId());
        commentDTO.setPostId(comment.getPostId());
        commentDTO.setWriterName(comment.getWriterName());
        commentDTO.setContent(comment.getContent());
        commentDTO.setDeleted(comment.getDeleted());
        commentDTO.setCreatedAt(comment.getCreatedAt());
        return commentDTO;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
