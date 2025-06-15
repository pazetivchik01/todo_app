package com.example.todoapp.Models;

public class LoginRequest {
    private String login;
    private String password;

    public LoginRequest(String email, String password) {
        this.login = email;
        this.password = password;
    }

    public String getEmail() {
        return login;
    }

    public void setEmail(String email) {
        this.login = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
