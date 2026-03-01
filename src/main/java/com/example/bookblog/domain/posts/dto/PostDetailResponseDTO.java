package com.example.bookblog.domain.posts.dto;

import com.example.bookblog.domain.comments.dto.CommentDTO;

import java.util.ArrayList;
import java.util.List;

public class PostDetailResponseDTO {

    private PostDTO post;
    private List<PostDTO> relatedPosts = new ArrayList<>();
    private List<CommentDTO> comments = new ArrayList<>();

    public PostDTO getPost() {
        return post;
    }

    public void setPost(PostDTO post) {
        this.post = post;
    }

    public List<PostDTO> getRelatedPosts() {
        return relatedPosts;
    }

    public void setRelatedPosts(List<PostDTO> relatedPosts) {
        this.relatedPosts = relatedPosts;
    }

    public List<CommentDTO> getComments() {
        return comments;
    }

    public void setComments(List<CommentDTO> comments) {
        this.comments = comments;
    }
}
