package com.example.taskmaster.dto;

import com.example.taskmaster.Entity.AttachmentEntity;
import com.example.taskmaster.Entity.UserEntity;
import com.example.taskmaster.Entity.commentsEntity;
import com.example.taskmaster.Entity.projectEntity;
import com.example.taskmaster.Entity.taskEntity;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class DtoMapper {

    private DtoMapper() {
    }

    public static UserProfileResponse toUserProfile(UserEntity user) {
        if (user == null) {
            return null;
        }
        UserProfileResponse response = new UserProfileResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setActive(user.getIsActive());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }

    public static CommentResponse toCommentResponse(commentsEntity comment) {
        CommentResponse response = new CommentResponse();
        response.setId(comment.getId());
        response.setComment(comment.getComment());
        response.setCreatedAt(comment.getDate());
        response.setAuthor(toUserProfile(comment.getAuthor()));
        return response;
    }

    public static AttachmentResponse toAttachmentResponse(AttachmentEntity attachment) {
        AttachmentResponse response = new AttachmentResponse();
        response.setId(attachment.getId());
        response.setOriginalFileName(attachment.getOriginalFileName());
        response.setContentType(attachment.getContentType());
        response.setSize(attachment.getSize());
        response.setCreatedAt(attachment.getCreatedAt());
        response.setUploadedBy(toUserProfile(attachment.getUploadedBy()));
        return response;
    }

    public static TaskResponse toTaskResponse(taskEntity task, boolean includeDetails) {
        TaskResponse response = new TaskResponse();
        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setDueDate(task.getDueDate());
        response.setStatus(task.getStatus());
        response.setCreatedAt(task.getCreatedAt());
        response.setUpdatedAt(task.getUpdatedAt());
        response.setCompletedAt(task.getCompletedAt());
        if (task.getProject() != null) {
            response.setProjectId(task.getProject().getId());
            response.setProjectTitle(task.getProject().getTitle());
        }
        response.setAssignee(toUserProfile(task.getAssignedto()));
        if (includeDetails) {
            response.setComments(safeComments(task.getComments()));
            response.setAttachments(safeAttachments(task.getAttachments()));
        }
        return response;
    }

    public static ProjectResponse toProjectResponse(projectEntity project, boolean includeTasks) {
        ProjectResponse response = new ProjectResponse();
        response.setId(project.getId());
        response.setTitle(project.getTitle());
        response.setDescription(project.getDescription());
        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());
        response.setOwner(toUserProfile(project.getOwner()));
        response.setMembers(project.getMembers() == null ? Collections.emptyList() :
                project.getMembers().stream().map(DtoMapper::toUserProfile).collect(Collectors.toList()));
        if (includeTasks) {
            response.setTasks(project.getTasks() == null ? Collections.emptyList() :
                    project.getTasks().stream().map(task -> toTaskResponse(task, false)).collect(Collectors.toList()));
        }
        return response;
    }

    private static List<CommentResponse> safeComments(List<commentsEntity> comments) {
        if (comments == null) {
            return Collections.emptyList();
        }
        return comments.stream().map(DtoMapper::toCommentResponse).collect(Collectors.toList());
    }

    private static List<AttachmentResponse> safeAttachments(List<AttachmentEntity> attachments) {
        if (attachments == null) {
            return Collections.emptyList();
        }
        return attachments.stream().map(DtoMapper::toAttachmentResponse).collect(Collectors.toList());
    }
}
