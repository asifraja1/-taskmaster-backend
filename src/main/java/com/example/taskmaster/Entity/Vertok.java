package com.example.taskmaster.Entity;

import jakarta.persistence.*;

import java.util.Date;

@Entity
public class Vertok {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne
    private UserEntity user;
    private String token;

    private Date date;

    public Vertok(Long id, UserEntity user, String token, Date date) {
        this.id = id;
        this.user = user;
        this.token = token;
        this.date = date;
    }

    public Vertok() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
