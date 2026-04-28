package com.example.taskmaster.dto;

public class CommentDto {
    private  String comment;

    public CommentDto(String comment) {
        this.comment = comment;
    }

    public CommentDto() {};

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
