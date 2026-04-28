package com.example.taskmaster.dto;

import java.util.Date;

public class CommentResponse {

    private Long id;
    private String comment;
    private Date createdAt;
    private UserProfileResponse author;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public UserProfileResponse getAuthor() {
        return author;
    }

    public void setAuthor(UserProfileResponse author) {
        this.author = author;
    }
}
