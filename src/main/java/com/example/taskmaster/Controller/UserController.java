package com.example.taskmaster.Controller;

import com.example.taskmaster.Entity.UserEntity;
import com.example.taskmaster.Service.UserService;
import com.example.taskmaster.Service.VertokService;
import com.example.taskmaster.dto.AuthRequest;
import com.example.taskmaster.dto.AuthResponse;
import com.example.taskmaster.dto.UpdateProfileRequest;
import com.example.taskmaster.dto.UserProfileResponse;
import com.example.taskmaster.dto.Userdto;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
public class UserController {

    private final UserService userService;
    private final com.example.taskmaster.Service.EmailService emailService;
    private final VertokService vertokService;

    public UserController(UserService userService,
                          com.example.taskmaster.Service.EmailService emailService,
                          VertokService vertokService) {
        this.userService = userService;
        this.emailService = emailService;
        this.vertokService = vertokService;
    }

    @PostMapping("/register")
    public UserProfileResponse registerUser(@Valid @RequestBody Userdto userdto) {
        UserEntity userEntity = userService.add(userdto);
        String token = UUID.randomUUID().toString();
        String verificationLink = "http://localhost:9080/verificationtoken1?token=" + token;
        String message = "Hi " + userEntity.getUsername() + ",\n\n"
                + "Thank you for registering with us!\n\n"
                + "To complete your registration and activate your account, "
                + "please verify your email by clicking the link below:\n\n"
                + verificationLink + "\n\n"
                + "This link will expire in 1 hour.\n\n"
                + "If you did not create this account, please ignore this email.\n\n"
                + "Best regards,\n"
                + "Team TaskMaster";

        emailService.sendEmail(
                userEntity.getEmail(),message
        );
        vertokService.savvertok(userEntity, token);
        return userService.getProfile(userEntity.getUsername());
    }

    @PostMapping("/signin")
    public AuthResponse signuser(@Valid @RequestBody AuthRequest request) {
        return userService.sign(request);
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('USER')")
    public UserProfileResponse getProfile(Authentication authentication) {
        return userService.getProfile(authentication.getName());
    }

    @PatchMapping("/me")
    @PreAuthorize("hasAnyRole('USER')")
    public UserProfileResponse updateProfile(@Valid @RequestBody UpdateProfileRequest request,
                                             Authentication authentication) {
        return userService.updateProfile(authentication.getName(), request);
    }

    @PostMapping("/logout")
    public String logout() {
        return "Logout is handled client-side by deleting the JWT token.";
    }
}
