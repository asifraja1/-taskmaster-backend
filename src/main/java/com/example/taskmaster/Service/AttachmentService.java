package com.example.taskmaster.Service;

import com.example.taskmaster.Entity.AttachmentEntity;
import com.example.taskmaster.Entity.UserEntity;
import com.example.taskmaster.Entity.taskEntity;
import com.example.taskmaster.dto.AttachmentResponse;
import com.example.taskmaster.dto.DtoMapper;
import com.example.taskmaster.exception.BadRequestException;
import com.example.taskmaster.repository.AttachmentRepository;
import com.example.taskmaster.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final TaskService taskService;
    private final UserRepository userRepository;
    private final Path uploadPath;

    public AttachmentService(AttachmentRepository attachmentRepository,
                             TaskService taskService,
                             UserRepository userRepository,
                             @Value("${app.attachments.upload-dir:uploads}") String uploadDir) {
        this.attachmentRepository = attachmentRepository;
        this.taskService = taskService;
        this.userRepository = userRepository;
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public AttachmentResponse upload(Long taskId, MultipartFile file, String username) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Attachment file is required");
        }
        taskEntity task = taskService.findTask(taskId);
        taskService.getTask(taskId, username);
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("User not found"));
        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "attachment" : file.getOriginalFilename());
        String storedName = UUID.randomUUID() + "-" + originalName;

        try {
            Files.createDirectories(uploadPath);
            Files.copy(file.getInputStream(), uploadPath.resolve(storedName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BadRequestException("Failed to store attachment");
        }

        AttachmentEntity attachment = new AttachmentEntity();
        attachment.setTask(task);
        attachment.setUploadedBy(user);
        attachment.setOriginalFileName(originalName);
        attachment.setStoredFileName(storedName);
        attachment.setContentType(file.getContentType() == null ? MediaType.APPLICATION_OCTET_STREAM_VALUE : file.getContentType());
        attachment.setSize(file.getSize());
        attachment.setCreatedAt(new Date());
        return DtoMapper.toAttachmentResponse(attachmentRepository.save(attachment));
    }

    public List<AttachmentResponse> listForTask(Long taskId, String username) {
        taskService.getTask(taskId, username);
        return attachmentRepository.findByTask_IdOrderByCreatedAtAsc(taskId).stream()
                .map(DtoMapper::toAttachmentResponse)
                .toList();
    }

    public ResponseEntity<Resource> download(Long attachmentId, String username) {
        AttachmentEntity attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new BadRequestException("Attachment not found"));
        taskService.getTask(attachment.getTask().getId(), username);
        Path filePath = uploadPath.resolve(attachment.getStoredFileName());
        Resource resource = new FileSystemResource(filePath);
        if (!resource.exists()) {
            throw new BadRequestException("Attachment file not found");
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(attachment.getOriginalFileName())
                        .build()
                        .toString())
                .contentType(MediaType.parseMediaType(attachment.getContentType()))
                .body(resource);
    }
}
