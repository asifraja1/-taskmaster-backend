package com.example.taskmaster.repository;

import com.example.taskmaster.Entity.Vertok;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface Vertokrepository extends JpaRepository<Vertok, Long> {
    Vertok findByToken(String token);


}
