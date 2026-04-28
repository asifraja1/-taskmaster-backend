package com.example.taskmaster.dto;

import java.util.Date;

public class TaskDto {

    private String title;
    private String description;


    public TaskDto(String title, String description) {
        this.title = title;
        this.description = description;

    }

    public TaskDto() {};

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


}
