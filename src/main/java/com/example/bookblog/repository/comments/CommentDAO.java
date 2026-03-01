package com.example.bookblog.repository.comments;

import com.example.bookblog.domain.comments.mapper.CommentMapper;
import com.example.bookblog.domain.comments.model.Comment;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CommentDAO {

    private final CommentMapper commentMapper;

    public CommentDAO(CommentMapper commentMapper) {
        this.commentMapper = commentMapper;
    }

    public void save(Comment comment) {
        commentMapper.insert(comment);
    }

    public List<Comment> findByPostId(Long postId) {
        return commentMapper.findByPostId(postId);
    }
}
