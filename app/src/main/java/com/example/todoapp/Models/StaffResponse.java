package com.example.todoapp.Models;

import com.google.gson.annotations.SerializedName;

public class StaffResponse {
    @SerializedName("surname")
    private String surname;

    @SerializedName("first_name")
    private String firstName;

    @SerializedName("message")
    private String message;

    public String getSurname() {
        return surname;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getMessage() {
        return message;
    }
}