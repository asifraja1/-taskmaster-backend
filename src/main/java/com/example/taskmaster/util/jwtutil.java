package com.example.taskmaster.util;

import com.example.taskmaster.Entity.UserEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class jwtutil {

    private final SecretKey key;
    private final long expirationMs;

    public jwtutil(
            @Value("${app.jwt.secret:taskmaster-secret-key-taskmaster-secret-key-123456}") String secret,
            @Value("${app.jwt.expiration-ms:3600000}") long expirationMs
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.expirationMs = expirationMs;
    }

    public String generatejwttoken(UserEntity user) {
        return Jwts.builder()
                .subject(user.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .claim("roles", "ROLE_" + user.getRole())
                .signWith(key)
                .compact();
    }

    public Claims validatesignedtoken(String jwttoken) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(jwttoken)
                .getPayload();
    }
}