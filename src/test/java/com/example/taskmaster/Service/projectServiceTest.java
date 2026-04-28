package com.example.taskmaster.Service;

import com.example.taskmaster.Entity.UserEntity;
import com.example.taskmaster.Entity.projectEntity;
import com.example.taskmaster.dto.ProjectRequest;
import com.example.taskmaster.dto.ProjectResponse;
import com.example.taskmaster.exception.BadRequestException;
import com.example.taskmaster.repository.UserRepository;
import com.example.taskmaster.repository.projectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class projectServiceTest {

    @Mock
    private projectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private projectService projectService;

    @Test
    void save1CreatesProjectAndAddsOwnerAsMember() {
        UserEntity owner = new UserEntity();
        owner.setId(1L);
        owner.setUsername("owner");
        owner.setEmail("owner@example.com");

        ProjectRequest request = new ProjectRequest();
        request.setTitle("Taskmaster");
        request.setDescription("Backend work");

        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(owner));
        when(projectRepository.save(any(projectEntity.class))).thenAnswer(invocation -> {
            projectEntity project = invocation.getArgument(0);
            project.setId(10L);
            return project;
        });

        ProjectResponse response = projectService.save1(request, "owner");

        assertEquals(10L, response.getId());
        assertEquals(1, response.getMembers().size());
        assertEquals("owner", response.getMembers().get(0).getUsername());
    }

    @Test
    void addMembersRejectsUnknownUsers() {
        UserEntity owner = new UserEntity();
        owner.setId(1L);
        owner.setUsername("owner");

        projectEntity project = new projectEntity();
        project.setId(12L);
        project.setOwner(owner);
        project.setMembers(new ArrayList<>(List.of(owner)));

        when(projectRepository.findById(12L)).thenReturn(Optional.of(project));
        when(userRepository.findAllById(List.of(2L))).thenReturn(List.of());

        assertThrows(BadRequestException.class, () -> projectService.addMembers(12L, List.of(2L), "owner"));
    }
}
