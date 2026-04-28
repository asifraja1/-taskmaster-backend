package com.example.taskmaster.Controller;

import com.example.taskmaster.Service.CommentService;
import com.example.taskmaster.dto.CommentCreateRequest;
import com.example.taskmaster.dto.CommentResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CommentController {

    private final CommentService comments;

    public CommentController(CommentService comments) {
        this.comments = comments;
    }

    @PostMapping({"/comment", "/comments"})
    @PreAuthorize("hasAnyRole('USER')")
    public CommentResponse sav(@Valid @RequestBody CommentCreateRequest comment, Authentication authentication) {
        return comments.sav1(comment, authentication.getName());
    }
}
