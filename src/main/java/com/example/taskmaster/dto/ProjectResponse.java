package com.example.taskmaster.dto;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ProjectResponse {

    private Long id;
    private String title;
    private String description;
    private Date createdAt;
    private Date updatedAt;
    private UserProfileResponse owner;
    private List<UserProfileResponse> members = new ArrayList<>();
    private List<TaskResponse> tasks = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public UserProfileResponse getOwner() {
        return owner;
    }

    public void setOwner(UserProfileResponse owner) {
        this.owner = owner;
    }

    public List<UserProfileResponse> getMembers() {
        return members;
    }

    public void setMembers(List<UserProfileResponse> members) {
        this.members = members;
    }

    public List<TaskResponse> getTasks() {
        return tasks;
    }

    public void setTasks(List<TaskResponse> tasks) {
        this.tasks = tasks;
    }
}
