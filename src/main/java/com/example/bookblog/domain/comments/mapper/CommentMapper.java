package com.example.bookblog.domain.comments.mapper;

import com.example.bookblog.domain.comments.model.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper {

    int insert(Comment comment);

    List<Comment> findByPostId(@Param("postId") Long postId);
}

