package com.example.taskmaster.Service;

import com.example.taskmaster.Entity.AttachmentEntity;
import com.example.taskmaster.Entity.UserEntity;
import com.example.taskmaster.Entity.taskEntity;
import com.example.taskmaster.dto.AttachmentResponse;
import com.example.taskmaster.repository.AttachmentRepository;
import com.example.taskmaster.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttachmentServiceTest {

    @Mock
    private AttachmentRepository attachmentRepository;

    @Mock
    private TaskService taskService;

    @Mock
    private UserRepository userRepository;

    @TempDir
    Path tempDir;

    @Test
    void uploadStoresAttachmentMetadata() {
        AttachmentService attachmentService = new AttachmentService(
                attachmentRepository,
                taskService,
                userRepository,
                tempDir.toString()
        );

        taskEntity task = new taskEntity();
        task.setId(10L);

        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setUsername("owner");

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "notes.txt",
                "text/plain",
                "hello".getBytes()
        );

        when(taskService.findTask(10L)).thenReturn(task);
        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(user));
        when(attachmentRepository.save(any(AttachmentEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AttachmentResponse response = attachmentService.upload(10L, file, "owner");

        assertEquals("notes.txt", response.getOriginalFileName());
        assertEquals("text/plain", response.getContentType());
        assertEquals(5L, response.getSize());
    }
}
