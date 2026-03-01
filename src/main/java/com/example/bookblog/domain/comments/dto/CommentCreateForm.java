package com.example.bookblog.domain.comments.dto;

public class CommentCreateForm {

    private Long postId;
    private String redirectSlug;
    private String writerName;
    private String content;

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public String getRedirectSlug() {
        return redirectSlug;
    }

    public void setRedirectSlug(String redirectSlug) {
        this.redirectSlug = redirectSlug;
    }

    public String getWriterName() {
        return writerName;
    }

    public void setWriterName(String writerName) {
        this.writerName = writerName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}

