package com.example.taskmaster.repository;

import com.example.taskmaster.Entity.AttachmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttachmentRepository extends JpaRepository<AttachmentEntity, Long> {
    List<AttachmentEntity> findByTask_IdOrderByCreatedAtAsc(Long taskId);
}
