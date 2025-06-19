package com.example.todoapp;


import com.example.todoapp.Models.CreateStaffRequest;
import com.example.todoapp.Models.CreateStaffResponse;
import com.example.todoapp.Models.LoginRequest;
import com.example.todoapp.Models.LoginResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {
    // Эндпоинт для авторизации
    @POST("auth/login")
    Call<LoginResponse> loginUser(@Body LoginRequest loginRequest);
    @POST("user/register")
    Call<CreateStaffResponse> createUser(@Body CreateStaffRequest createStaffRequest);

    // Эндпоинт для регистрации (если нужно)
//    @POST("auth/register")
//    Call<RegisterResponse> registerUser(@Body RegisterRequest registerRequest);
}