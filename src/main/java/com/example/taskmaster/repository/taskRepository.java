package com.example.taskmaster.repository;

import com.example.taskmaster.Entity.taskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface taskRepository extends JpaRepository<taskEntity, Long>, JpaSpecificationExecutor<taskEntity> {
}
