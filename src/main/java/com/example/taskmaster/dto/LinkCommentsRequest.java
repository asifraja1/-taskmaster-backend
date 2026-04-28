package com.example.taskmaster.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class LinkCommentsRequest {

    @NotEmpty
    private List<Long> commentIds;

    public List<Long> getCommentIds() {
        return commentIds;
    }

    public void setCommentIds(List<Long> commentIds) {
        this.commentIds = commentIds;
    }
}
