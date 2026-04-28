package com.example.taskmaster.repository;

import com.example.taskmaster.Entity.projectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface projectRepository extends JpaRepository<projectEntity,Long> {

}
