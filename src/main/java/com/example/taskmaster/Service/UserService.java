package com.example.taskmaster.Service;

import com.example.taskmaster.Entity.UserEntity;
import com.example.taskmaster.dto.AuthRequest;
import com.example.taskmaster.dto.AuthResponse;
import com.example.taskmaster.dto.DtoMapper;
import com.example.taskmaster.dto.UpdateProfileRequest;
import com.example.taskmaster.dto.UserProfileResponse;
import com.example.taskmaster.dto.Userdto;
import com.example.taskmaster.exception.BadRequestException;
import com.example.taskmaster.repository.UserRepository;
import com.example.taskmaster.util.jwtutil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final jwtutil jwtutil;

    public UserService(UserRepository userRepository,
                       BCryptPasswordEncoder bCryptPasswordEncoder,
                       jwtutil jwtutil) {
        this.userRepository = userRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.jwtutil = jwtutil;
    }

    public UserEntity add(Userdto userdto) {
        if (userRepository.findByEmail(userdto.getEmail()).isPresent()) {
            throw new BadRequestException("Email is already registered");
        }
        if (userRepository.findByUsername(userdto.getUsername()).isPresent()) {
            throw new BadRequestException("Username is already registered");
        }
        UserEntity userEntity = new UserEntity();
        userEntity.setUsername(userdto.getUsername());
        userEntity.setPassword(bCryptPasswordEncoder.encode(userdto.getPassword()));
        userEntity.setRole("USER");
        userEntity.setEmail(userdto.getEmail());
        userEntity.setCreatedAt(new Date());
        userEntity.setUpdatedAt(new Date());
        userEntity.setIsActive(false);
        return userRepository.save(userEntity);
    }

    public AuthResponse sign(AuthRequest request) {
        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));
        if (!user.getIsActive()) {
            throw new BadRequestException("User is not active");
        }
        boolean ispassmatch = bCryptPasswordEncoder.matches(request.getPassword(), user.getPassword());
        if (!ispassmatch) {
            throw new BadRequestException("User password does not match");
        }
        return new AuthResponse(jwtutil.generatejwttoken(user), user.getUsername(), user.getEmail());
    }

    public UserEntity getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("User not found"));
    }

    public UserEntity getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("User not found"));
    }

    public UserProfileResponse getProfile(String username) {
        return DtoMapper.toUserProfile(getByUsername(username));
    }

    public UserProfileResponse updateProfile(String currentUsername, UpdateProfileRequest request) {
        UserEntity user = getByUsername(currentUsername);
        userRepository.findByEmail(request.getEmail())
                .filter(other -> !other.getId().equals(user.getId()))
                .ifPresent(other -> {
                    throw new BadRequestException("Email is already in use");
                });
        userRepository.findByUsername(request.getUsername())
                .filter(other -> !other.getId().equals(user.getId()))
                .ifPresent(other -> {
                    throw new BadRequestException("Username is already in use");
                });
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setUpdatedAt(new Date());
        return DtoMapper.toUserProfile(userRepository.save(user));
    }
}
