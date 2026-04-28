package com.example.taskmaster.Service;

import com.example.taskmaster.Entity.TaskStatus;
import com.example.taskmaster.Entity.UserEntity;
import com.example.taskmaster.Entity.commentsEntity;
import com.example.taskmaster.Entity.projectEntity;
import com.example.taskmaster.Entity.taskEntity;
import com.example.taskmaster.dto.CommentCreateRequest;
import com.example.taskmaster.dto.LinkCommentsRequest;
import com.example.taskmaster.dto.TaskAssignRequest;
import com.example.taskmaster.dto.TaskCreateRequest;
import com.example.taskmaster.dto.TaskResponse;
import com.example.taskmaster.repository.CommentRepository;
import com.example.taskmaster.repository.UserRepository;
import com.example.taskmaster.repository.projectRepository;
import com.example.taskmaster.repository.taskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private taskRepository taskRepository;

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private projectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private projectService projectService;

    @InjectMocks
    private TaskService taskService;

    @Test
    void savCreatesTaskInsideProject() {
        UserEntity owner = new UserEntity();
        owner.setId(1L);
        owner.setUsername("owner");

        projectEntity project = new projectEntity();
        project.setId(9L);
        project.setTitle("Build API");
        project.setOwner(owner);
        project.setMembers(new ArrayList<>(List.of(owner)));
        project.setTasks(new ArrayList<>());

        TaskCreateRequest request = new TaskCreateRequest();
        request.setTitle("Create endpoint");
        request.setDescription("Build tasks API");
        request.setProjectId(9L);

        when(projectRepository.findById(9L)).thenReturn(Optional.of(project));
        when(taskRepository.save(any(taskEntity.class))).thenAnswer(invocation -> {
            taskEntity task = invocation.getArgument(0);
            task.setId(100L);
            return task;
        });
        doNothing().when(projectService).ensureMember(project, "owner");

        TaskResponse response = taskService.sav(request, "owner");

        assertEquals(100L, response.getId());
        assertEquals(TaskStatus.OPEN, response.getStatus());
        assertEquals(9L, response.getProjectId());
    }

    @Test
    void assignTaskUsesProjectMemberAsAssignee() {
        UserEntity owner = new UserEntity();
        owner.setId(1L);
        owner.setUsername("owner");

        UserEntity assignee = new UserEntity();
        assignee.setId(2L);
        assignee.setUsername("member");

        projectEntity project = new projectEntity();
        project.setId(9L);
        project.setOwner(owner);
        project.setMembers(new ArrayList<>(List.of(owner, assignee)));

        taskEntity task = new taskEntity();
        task.setId(10L);
        task.setTitle("Task");
        task.setDescription("desc");
        task.setProject(project);

        TaskAssignRequest request = new TaskAssignRequest();
        request.setUserId(2L);

        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(userRepository.findById(2L)).thenReturn(Optional.of(assignee));
        when(taskRepository.save(task)).thenReturn(task);
        doNothing().when(projectService).ensureMember(project, "owner");

        TaskResponse response = taskService.assignTask(10L, request, "owner");

        assertEquals("member", response.getAssignee().getUsername());
    }

    @Test
    void addCommentsStoresAuthorAndReturnsResponses() {
        UserEntity owner = new UserEntity();
        owner.setId(1L);
        owner.setUsername("owner");

        projectEntity project = new projectEntity();
        project.setId(9L);
        project.setOwner(owner);
        project.setMembers(new ArrayList<>(List.of(owner)));

        taskEntity task = new taskEntity();
        task.setId(10L);
        task.setTitle("Task");
        task.setDescription("desc");
        task.setProject(project);
        task.setComments(new ArrayList<>());

        CommentCreateRequest request = new CommentCreateRequest();
        request.setComment("Looks good");

        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(owner));
        when(commentRepository.save(any(commentsEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(taskRepository.save(task)).thenReturn(task);
        doNothing().when(projectService).ensureMember(project, "owner");

        assertEquals(1, taskService.addComments(10L, List.of(request), "owner").size());
    }

    @Test
    void assigncommenttotaskLinksExistingComments() {
        UserEntity owner = new UserEntity();
        owner.setId(1L);
        owner.setUsername("owner");

        projectEntity project = new projectEntity();
        project.setId(9L);
        project.setOwner(owner);
        project.setMembers(new ArrayList<>(List.of(owner)));

        taskEntity task = new taskEntity();
        task.setId(10L);
        task.setTitle("Task");
        task.setDescription("desc");
        task.setProject(project);
        task.setComments(new ArrayList<>());

        commentsEntity comment = new commentsEntity();
        comment.setId(20L);
        comment.setComment("Existing");

        LinkCommentsRequest request = new LinkCommentsRequest();
        request.setCommentIds(List.of(20L));

        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(commentRepository.findAllById(List.of(20L))).thenReturn(List.of(comment));
        when(commentRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(taskRepository.save(task)).thenReturn(task);
        doNothing().when(projectService).ensureMember(project, "owner");

        assertEquals(1, taskService.assigncommenttotask(10L, request, "owner").size());
    }
}
