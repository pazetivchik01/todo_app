package com.example.todoapp.Models;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    @SerializedName("token")
    private String token;

    @SerializedName("Message")
    private String message;

    @SerializedName("user")
    private User user;


    public String getToken() { return token; }
    public String getMessage() { return message; }
    public User getUser() { return user; }

    public static class User {
        @SerializedName("userId")
        private int userId;

        @SerializedName("login")
        private String login;

        @SerializedName("role")
        private String role;

        @SerializedName("firstName")
        private String firstName;

        @SerializedName("lastName")
        private String lastName;

        // Геттеры
        public int getUserId() { return userId; }
        public String getLogin() { return login; }
        public String getRole() { return role; }
        public String getFirstName() { return firstName; }
        public String getLastName() { return lastName; }
    }
}