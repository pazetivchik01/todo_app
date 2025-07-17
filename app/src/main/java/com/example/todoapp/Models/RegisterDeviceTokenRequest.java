package com.example.todoapp.Models;

public class RegisterDeviceTokenRequest {
    public String deviceToken;
    public String deviceType;

    public RegisterDeviceTokenRequest() {}

    public RegisterDeviceTokenRequest(String deviceToken, String deviceType) {
        this.deviceToken = deviceToken;
        this.deviceType = deviceType;
    }
}
