package com.example.taskmaster.Service;

import com.example.taskmaster.Entity.TaskStatus;
import com.example.taskmaster.Entity.UserEntity;
import com.example.taskmaster.Entity.commentsEntity;
import com.example.taskmaster.Entity.projectEntity;
import com.example.taskmaster.Entity.taskEntity;
import com.example.taskmaster.dto.CommentCreateRequest;
import com.example.taskmaster.dto.CommentResponse;
import com.example.taskmaster.dto.DtoMapper;
import com.example.taskmaster.dto.LinkCommentsRequest;
import com.example.taskmaster.dto.TaskAssignRequest;
import com.example.taskmaster.dto.TaskCreateRequest;
import com.example.taskmaster.dto.TaskResponse;
import com.example.taskmaster.dto.TaskUpdateRequest;
import com.example.taskmaster.exception.BadRequestException;
import com.example.taskmaster.exception.taskNotFoundException;
import com.example.taskmaster.repository.CommentRepository;
import com.example.taskmaster.repository.UserRepository;
import com.example.taskmaster.repository.projectRepository;
import com.example.taskmaster.repository.taskRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class TaskService {

    private final taskRepository taskrepo;
    private final CommentRepository commentrepo;
    private final projectRepository projectRepository;
    private final UserRepository userRepository;
    private final projectService projectService;

    public TaskService(taskRepository taskrepo,
                       CommentRepository commentrepo,
                       projectRepository projectRepository,
                       UserRepository userRepository,
                       projectService projectService) {
        this.taskrepo = taskrepo;
        this.commentrepo = commentrepo;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.projectService = projectService;
    }

    public TaskResponse sav(TaskCreateRequest request, String username) {
        projectEntity project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new BadRequestException("Project not found"));
        projectService.ensureMember(project, username);

        taskEntity task = new taskEntity();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());
        task.setStatus(TaskStatus.OPEN);
        task.setCreatedAt(new Date());
        task.setUpdatedAt(new Date());
        task.setProject(project);

        if (request.getAssignedUserId() != null) {
            task.setAssignedto(validateAssignee(project, request.getAssignedUserId()));
        }

        taskEntity saved = taskrepo.save(task);
        project.getTasks().add(saved);
        return DtoMapper.toTaskResponse(saved, true);
    }

    public Page<TaskResponse> listTasks(String username,
                                        TaskStatus status,
                                        Long projectId,
                                        String assignedTo,
                                        String q,
                                        Pageable pageable) {
        Specification<taskEntity> spec = (root, query, cb) -> cb.conjunction();

        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (projectId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("project").get("id"), projectId));
        }
        if (assignedTo != null && !assignedTo.isBlank()) {
            String targetUsername = "me".equalsIgnoreCase(assignedTo) ? username : assignedTo;
            spec = spec.and((root, query, cb) -> cb.equal(root.get("assignedto").get("username"), targetUsername));
        }
        if (q != null && !q.isBlank()) {
            String pattern = "%" + q.toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern)
            ));
        }

        Specification<taskEntity> visibility = (root, query, cb) -> {
            query.distinct(true);
            return cb.or(
                    cb.equal(root.get("project").get("owner").get("username"), username),
                    cb.equal(root.join("project").join("members").get("username"), username)
            );
        };

        return taskrepo.findAll(spec.and(visibility), pageable)
                .map(task -> DtoMapper.toTaskResponse(task, false));
    }

    public TaskResponse getTask(Long taskid, String username) {
        taskEntity task = findTask(taskid);
        projectService.ensureMember(task.getProject(), username);
        return DtoMapper.toTaskResponse(task, true);
    }

    public TaskResponse updateTask(Long taskid, TaskUpdateRequest request, String username) {
        taskEntity task = findTask(taskid);
        projectService.ensureMember(task.getProject(), username);

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null && !request.getDescription().isBlank()) {
            task.setDescription(request.getDescription());
        }
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }
        if (request.getAssignedUserId() != null) {
            task.setAssignedto(validateAssignee(task.getProject(), request.getAssignedUserId()));
        }
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
            task.setCompletedAt(request.getStatus() == TaskStatus.COMPLETED ? new Date() : null);
        }
        task.setUpdatedAt(new Date());
        return DtoMapper.toTaskResponse(taskrepo.save(task), true);
    }

    public TaskResponse assignTask(Long taskid, TaskAssignRequest request, String username) {
        taskEntity task = findTask(taskid);
        projectService.ensureMember(task.getProject(), username);
        task.setAssignedto(validateAssignee(task.getProject(), request.getUserId()));
        task.setUpdatedAt(new Date());
        return DtoMapper.toTaskResponse(taskrepo.save(task), true);
    }

    public void deleteTask(Long taskid, String username) {
        taskEntity task = findTask(taskid);
        projectService.ensureOwner(task.getProject(), username);
        taskrepo.delete(task);
    }

    public List<CommentResponse> addComments(Long taskid, List<CommentCreateRequest> comments, String username) {
        taskEntity task = findTask(taskid);
        UserEntity author = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("User not found"));
        projectService.ensureMember(task.getProject(), username);

        List<commentsEntity> savedComments = comments.stream().map(request -> {
            commentsEntity comment = new commentsEntity();
            comment.setComment(request.getComment());
            comment.setDate(new Date());
            comment.setTask(task);
            comment.setAuthor(author);
            return commentrepo.save(comment);
        }).toList();

        task.getComments().addAll(savedComments);
        taskrepo.save(task);
        return savedComments.stream().map(DtoMapper::toCommentResponse).toList();
    }

    public List<CommentResponse> assigncommenttotask(Long taskid, LinkCommentsRequest request, String username) {
        taskEntity task = findTask(taskid);
        projectService.ensureMember(task.getProject(), username);
        List<commentsEntity> comments = commentrepo.findAllById(request.getCommentIds());
        if (comments.size() != request.getCommentIds().size()) {
            throw new BadRequestException("One or more comments were not found");
        }
        comments.forEach(comment -> comment.setTask(task));
        List<commentsEntity> savedComments = commentrepo.saveAll(comments);
        task.getComments().addAll(savedComments);
        taskrepo.save(task);
        return savedComments.stream().map(DtoMapper::toCommentResponse).toList();
    }

    public List<CommentResponse> listComments(Long taskid, String username) {
        taskEntity task = findTask(taskid);
        projectService.ensureMember(task.getProject(), username);
        return commentrepo.findByTask_IdOrderByDateAsc(taskid).stream()
                .map(DtoMapper::toCommentResponse)
                .toList();
    }

    public taskEntity findTask(Long taskid) {
        return taskrepo.findById(taskid)
                .orElseThrow(() -> new taskNotFoundException("task not found"));
    }

    private UserEntity validateAssignee(projectEntity project, Long userId) {
        UserEntity assignee = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("Assignee not found"));
        boolean member = project.getOwner().getId().equals(userId)
                || project.getMembers().stream().anyMatch(existing -> existing.getId().equals(userId));
        if (!member) {
            throw new BadRequestException("Assignee must be a project member");
        }
        return assignee;
    }
}
