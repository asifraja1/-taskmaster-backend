package com.example.taskmaster.Service;

import com.example.taskmaster.Entity.UserEntity;
import com.example.taskmaster.Entity.commentsEntity;
import com.example.taskmaster.dto.CommentCreateRequest;
import com.example.taskmaster.dto.CommentResponse;
import com.example.taskmaster.dto.DtoMapper;
import com.example.taskmaster.exception.BadRequestException;
import com.example.taskmaster.repository.CommentRepository;
import com.example.taskmaster.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class CommentService {

    private final CommentRepository cr;
    private final UserRepository userRepository;

    public CommentService(CommentRepository cr, UserRepository userRepository) {
        this.cr = cr;
        this.userRepository = userRepository;
    }

    public CommentResponse sav1(CommentCreateRequest comment, String username) {
        UserEntity author = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("User not found"));
        commentsEntity comment1 = new commentsEntity();
        comment1.setComment(comment.getComment());
        comment1.setDate(new Date());
        comment1.setAuthor(author);
        return DtoMapper.toCommentResponse(cr.save(comment1));
    }
}
