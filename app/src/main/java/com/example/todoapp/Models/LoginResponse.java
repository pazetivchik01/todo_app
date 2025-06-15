package com.example.todoapp.Models;

public class LoginResponse {
    private String token;
    private String message;
    private boolean success;

    // Геттеры и сеттеры
    public String getToken() {
        return token;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}