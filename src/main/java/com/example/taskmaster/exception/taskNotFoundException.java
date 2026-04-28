package com.example.taskmaster.exception;

public class taskNotFoundException extends RuntimeException {
    public taskNotFoundException(String message) {
        super(message);
    }
}
