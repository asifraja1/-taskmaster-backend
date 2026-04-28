package com.example.taskmaster.Controller;

import com.example.taskmaster.Entity.TaskStatus;
import com.example.taskmaster.Service.AttachmentService;
import com.example.taskmaster.Service.TaskService;
import com.example.taskmaster.dto.AttachmentResponse;
import com.example.taskmaster.dto.CommentCreateRequest;
import com.example.taskmaster.dto.CommentResponse;
import com.example.taskmaster.dto.LinkCommentsRequest;
import com.example.taskmaster.dto.TaskAssignRequest;
import com.example.taskmaster.dto.TaskCreateRequest;
import com.example.taskmaster.dto.TaskResponse;
import com.example.taskmaster.dto.TaskUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
public class TaskController {

    private final TaskService tasks;
    private final AttachmentService attachmentService;

    public TaskController(TaskService tasks, AttachmentService attachmentService) {
        this.tasks = tasks;
        this.attachmentService = attachmentService;
    }

    @PostMapping({"/task", "/tasks"})
    @PreAuthorize("hasAnyRole('USER')")
    public TaskResponse addTask(@Valid @RequestBody TaskCreateRequest task, Authentication authentication) {
        return tasks.sav(task, authentication.getName());
    }

    @GetMapping("/tasks")
    @PreAuthorize("hasAnyRole('USER')")
    public Page<TaskResponse> listTasks(@RequestParam(required = false) TaskStatus status,
                                        @RequestParam(required = false) Long projectId,
                                        @RequestParam(required = false) String assignedTo,
                                        @RequestParam(required = false) String q,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        @RequestParam(defaultValue = "createdAt") String sortBy,
                                        @RequestParam(defaultValue = "desc") String direction,
                                        Authentication authentication) {
        Sort sort = "asc".equalsIgnoreCase(direction) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return tasks.listTasks(authentication.getName(), status, projectId, assignedTo, q, pageable);
    }

    @GetMapping("/tasks/{taskid}")
    @PreAuthorize("hasAnyRole('USER')")
    public TaskResponse getTask(@PathVariable("taskid") Long taskid, Authentication authentication) {
        return tasks.getTask(taskid, authentication.getName());
    }

    @PatchMapping("/tasks/{taskid}")
    @PreAuthorize("hasAnyRole('USER')")
    public TaskResponse updateTask(@PathVariable("taskid") Long taskid,
                                   @RequestBody TaskUpdateRequest request,
                                   Authentication authentication) {
        return tasks.updateTask(taskid, request, authentication.getName());
    }

    @DeleteMapping("/tasks/{taskid}")
    @PreAuthorize("hasAnyRole('USER')")
    public void deleteTask(@PathVariable("taskid") Long taskid, Authentication authentication) {
        tasks.deleteTask(taskid, authentication.getName());
    }

    @PostMapping("/tasks/{taskid}/assign")
    @PreAuthorize("hasAnyRole('USER')")
    public TaskResponse assignTask(@PathVariable("taskid") Long taskid,
                                   @Valid @RequestBody TaskAssignRequest request,
                                   Authentication authentication) {
        return tasks.assignTask(taskid, request, authentication.getName());
    }

    @PostMapping({"/task/{taskid}/comments", "/tasks/{taskid}/comments"})
    @PreAuthorize("hasAnyRole('USER')")
    public List<CommentResponse> addComment(@PathVariable("taskid") Long taskid,
                                            @Valid @RequestBody List<CommentCreateRequest> comments,
                                            Authentication authentication) {
        return tasks.addComments(taskid, comments, authentication.getName());
    }

    @PostMapping("/tasks/{taskid}/comments/link")
    @PreAuthorize("hasAnyRole('USER')")
    public List<CommentResponse> linkComments(@PathVariable("taskid") Long taskid,
                                              @Valid @RequestBody LinkCommentsRequest request,
                                              Authentication authentication) {
        return tasks.assigncommenttotask(taskid, request, authentication.getName());
    }

    @GetMapping("/tasks/{taskid}/comments")
    @PreAuthorize("hasAnyRole('USER')")
    public List<CommentResponse> listComments(@PathVariable("taskid") Long taskid, Authentication authentication) {
        return tasks.listComments(taskid, authentication.getName());
    }

    @PostMapping("/tasks/{taskid}/attachments")
    @PreAuthorize("hasAnyRole('USER')")
    public AttachmentResponse uploadAttachment(@PathVariable("taskid") Long taskid,
                                               @RequestParam("file") MultipartFile file,
                                               Authentication authentication) {
        return attachmentService.upload(taskid, file, authentication.getName());
    }

    @GetMapping("/tasks/{taskid}/attachments")
    @PreAuthorize("hasAnyRole('USER')")
    public List<AttachmentResponse> listAttachments(@PathVariable("taskid") Long taskid, Authentication authentication) {
        return attachmentService.listForTask(taskid, authentication.getName());
    }

    @GetMapping("/attachments/{attachmentId}")
    @PreAuthorize("hasAnyRole('USER')")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable Long attachmentId, Authentication authentication) {
        return attachmentService.download(attachmentId, authentication.getName());
    }
}
