package com.example.taskmaster.repository;

import com.example.taskmaster.Entity.commentsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<commentsEntity, Long> {
    List<commentsEntity> findByTask_IdOrderByDateAsc(Long taskId);
}
