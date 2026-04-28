package com.example.taskmaster.dto;

import java.util.Date;

public class AttachmentResponse {

    private Long id;
    private String originalFileName;
    private String contentType;
    private long size;
    private Date createdAt;
    private UserProfileResponse uploadedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public UserProfileResponse getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(UserProfileResponse uploadedBy) {
        this.uploadedBy = uploadedBy;
    }
}
