package com.example.todoapp.Models;

import com.google.gson.annotations.SerializedName;

public class RegisterDeviceTokenRequest {
    @SerializedName("token")
    public String deviceToken;
    @SerializedName("device")
    public String deviceType;

    public RegisterDeviceTokenRequest() {}

    public RegisterDeviceTokenRequest(String deviceToken, String deviceType) {
        this.deviceToken = deviceToken;
        this.deviceType = deviceType;
    }
}
