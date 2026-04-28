package com.example.taskmaster.Service;

import com.example.taskmaster.Entity.UserEntity;
import com.example.taskmaster.dto.AuthRequest;
import com.example.taskmaster.dto.AuthResponse;
import com.example.taskmaster.dto.UpdateProfileRequest;
import com.example.taskmaster.dto.Userdto;
import com.example.taskmaster.exception.BadRequestException;
import com.example.taskmaster.repository.UserRepository;
import com.example.taskmaster.util.jwtutil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private BCryptPasswordEncoder encoder;

    @Mock
    private jwtutil jwtutil;

    @InjectMocks
    private UserService userService;

    @Test
    void addHashesPasswordAndSavesUser() {
        Userdto request = new Userdto("asif", "secret", "asif@example.com");
        when(userRepository.findByEmail("asif@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByUsername("asif")).thenReturn(Optional.empty());
        when(encoder.encode("secret")).thenReturn("hashed-password");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserEntity saved = userService.add(request);

        assertEquals("hashed-password", saved.getPassword());
        assertEquals("USER", saved.getRole());
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void signReturnsJwtResponseForActiveUser() {
        AuthRequest request = new AuthRequest();
        request.setEmail("asif@example.com");
        request.setPassword("secret");

        UserEntity user = new UserEntity();
        user.setUsername("asif");
        user.setEmail("asif@example.com");
        user.setPassword("hashed");
        user.setRole("USER");
        user.setCreatedAt(new Date());
        user.setUpdatedAt(new Date());
        user.setIsActive(true);

        when(userRepository.findByEmail("asif@example.com")).thenReturn(Optional.of(user));
        when(encoder.matches("secret", "hashed")).thenReturn(true);
        when(jwtutil.generatejwttoken(user)).thenReturn("jwt-token");

        AuthResponse response = userService.sign(request);

        assertEquals("jwt-token", response.getToken());
        assertEquals("asif", response.getUsername());
    }

    @Test
    void updateProfileRejectsDuplicateEmail() {
        UserEntity current = new UserEntity();
        current.setId(1L);
        current.setUsername("asif");
        current.setEmail("asif@example.com");
        current.setUpdatedAt(new Date());

        UserEntity duplicate = new UserEntity();
        duplicate.setId(2L);
        duplicate.setEmail("used@example.com");

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setUsername("asif");
        request.setEmail("used@example.com");

        when(userRepository.findByUsername("asif")).thenReturn(Optional.of(current));
        when(userRepository.findByEmail("used@example.com")).thenReturn(Optional.of(duplicate));

        assertThrows(BadRequestException.class, () -> userService.updateProfile("asif", request));
    }
}
