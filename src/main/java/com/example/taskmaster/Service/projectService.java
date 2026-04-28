package com.example.taskmaster.Service;

import com.example.taskmaster.Entity.UserEntity;
import com.example.taskmaster.Entity.projectEntity;
import com.example.taskmaster.dto.DtoMapper;
import com.example.taskmaster.dto.ProjectRequest;
import com.example.taskmaster.dto.ProjectResponse;
import com.example.taskmaster.exception.BadRequestException;
import com.example.taskmaster.exception.ProjectNotFoundException;
import com.example.taskmaster.repository.UserRepository;
import com.example.taskmaster.repository.projectRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class projectService {

    private final projectRepository pr;
    private final UserRepository ur;

    public projectService(projectRepository pr, UserRepository ur) {
        this.pr = pr;
        this.ur = ur;
    }

    public ProjectResponse save1(ProjectRequest projectDto, String username) {
        UserEntity user = ur.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("User not found"));
        projectEntity project = new projectEntity();
        project.setTitle(projectDto.getTitle());
        project.setDescription(projectDto.getDescription());
        project.setOwner(user);
        project.setCreatedAt(new Date());
        project.setUpdatedAt(new Date());
        project.getMembers().add(user);
        return DtoMapper.toProjectResponse(pr.save(project), true);
    }

    public List<ProjectResponse> listForUser(String username) {
        UserEntity user = ur.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("User not found"));
        return pr.findAll().stream()
                .filter(project -> project.getOwner().getId().equals(user.getId())
                        || project.getMembers().stream().anyMatch(member -> member.getId().equals(user.getId())))
                .map(project -> DtoMapper.toProjectResponse(project, true))
                .toList();
    }

    @Transactional
    public ProjectResponse getProject(Long projectid, String username) {
        projectEntity project = findProject(projectid);
        ensureMember(project, username);
        return DtoMapper.toProjectResponse(project, true);
    }

    @Transactional
    public ProjectResponse updateProject(Long projectid, ProjectRequest request, String username) {
        projectEntity project = findProject(projectid);
        ensureOwner(project, username);
        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setUpdatedAt(new Date());
        return DtoMapper.toProjectResponse(pr.save(project), true);
    }

    @Transactional
    public ProjectResponse addMembers(Long projectid, List<Long> userIds, String username) {
        projectEntity project = findProject(projectid);
        ensureOwner(project, username);
        List<UserEntity> users = ur.findAllById(userIds);
        if (users.size() != userIds.size()) {
            throw new BadRequestException("One or more users were not found");
        }
        for (UserEntity user : users) {
            boolean exists = project.getMembers().stream()
                    .anyMatch(member -> member.getId().equals(user.getId()));
            if (!exists) {
                project.getMembers().add(user);
            }
        }
        project.setUpdatedAt(new Date());
        return DtoMapper.toProjectResponse(pr.save(project), true);
    }

    @Transactional
    public ProjectResponse removeMember(Long projectid, Long userId, String username) {
        projectEntity project = findProject(projectid);
        ensureOwner(project, username);
        if (project.getOwner().getId().equals(userId)) {
            throw new BadRequestException("Project owner cannot be removed from members");
        }
        boolean removed = project.getMembers().removeIf(member -> member.getId().equals(userId));
        if (!removed) {
            throw new BadRequestException("User is not a member of this project");
        }
        project.setUpdatedAt(new Date());
        return DtoMapper.toProjectResponse(pr.save(project), true);
    }

    public projectEntity findProject(Long projectid) {
        return pr.findById(projectid)
                .orElseThrow(() -> new ProjectNotFoundException("project not found"));
    }

    public void ensureOwner(projectEntity project, String username) {
        if (!project.getOwner().getUsername().equals(username)) {
            throw new BadRequestException("Only the project owner can perform this action");
        }
    }

    public void ensureMember(projectEntity project, String username) {
        boolean isMember = project.getOwner().getUsername().equals(username)
                || project.getMembers().stream().anyMatch(member -> member.getUsername().equals(username));
        if (!isMember) {
            throw new BadRequestException("You are not a member of this project");
        }
    }
}
