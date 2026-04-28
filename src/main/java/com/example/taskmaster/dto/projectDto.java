package com.example.taskmaster.dto;

import com.example.taskmaster.Entity.UserEntity;

import java.util.Date;

public class projectDto {
    private String title;
    private String description;
    private Date date;
    private UserEntity user;

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }

    public projectDto(String title, String description,  UserEntity user) {
       this.title = title;
        this.description = description;

        this.user = user;
    }
    public projectDto(){};

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
         this.description = description;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
