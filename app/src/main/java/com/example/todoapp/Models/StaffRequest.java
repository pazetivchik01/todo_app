package com.example.todoapp.Models;

import com.google.gson.annotations.SerializedName;

public class StaffRequest {
    @SerializedName("user_id")
    private int userId;
    @SerializedName("last_name")
    private String lastName;

    @SerializedName("first_name")
    private String firstName;

    @SerializedName("surname")
    private String surname;

    @SerializedName("login")
    private String login;

    @SerializedName("password_hash")
    private String passwordHash;

    @SerializedName("role")
    private String role;

    public StaffRequest(int userId) {
        this.userId = userId;
    }
    public StaffRequest(String surname, String firstName, String lastName, String role,
                        String login, String passwordHash) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.surname = surname;
        this.login = login;
        this.passwordHash = passwordHash;
        this.role = role;
    }
    public StaffRequest(int userId, String surname, String firstName, String lastName, String role,
                        String login, String passwordHash ) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.surname = surname;
        this.login = login;
        this.passwordHash = passwordHash;
        this.role = role;
        this.userId = userId;
    }


    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getSurname() {
        return surname;
    }

    public String getLogin() {
        return login;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}