package com.example.todoapp;


import com.example.todoapp.Models.RegisterDeviceTokenRequest;
import com.example.todoapp.Models.StaffRequest;
import com.example.todoapp.Models.StaffResponse;
import com.example.todoapp.Models.LoginRequest;
import com.example.todoapp.Models.LoginResponse;
import com.example.todoapp.Models.Task;
import com.example.todoapp.Models.TaskRequest;
import com.example.todoapp.Models.TaskResponse;
import com.example.todoapp.Models.TaskType;
import com.example.todoapp.Models.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {

    @POST("auth/login")
    Call<LoginResponse> loginUser(@Body LoginRequest loginRequest);
    @POST("user/register")
    Call<StaffResponse> createUser(@Body StaffRequest createStaffRequest);
    @GET("user/getAllByCreator")
    Call<List<User>> getAllUsers();
    @PUT("user/update")
    Call<StaffResponse> updateUser(@Body StaffRequest updateStaffRequest);
    @PUT("user/softDelete")
    Call<StaffResponse> softDeleteUser(@Body StaffRequest deleteStaffRequest);
    @GET("user/get/{idUser}")
    Call<User> getUserById(@Path("idUser") int userId);
    @GET("task/assigned-to")
    Call<List<Task>> getAssignedTasks();
    @GET("task/created-by")
    Call<List<Task>> getCreatedByUserTasks();
    @GET("tasktype")
    Call<List<TaskType>> getTaskTypes();
    @POST("task")
    Call<TaskResponse> createTask(@Body TaskRequest task);
    @PUT("task")
    Call<TaskResponse> updateTask(@Body TaskRequest task);
    @DELETE("task/{id}")
    Call<Void> deleteTask(@Path("id") int taskId);
    @PATCH("task/confirmed/{taskId}") // изменение состояния задачи
    Call<String> confirmedTask(@Path("taskId") int taskId, @Body boolean flag);

    @PATCH("task/status/{taskId}") // сдача задачи
    Call<String> confirmTask(@Path("taskId") int taskId);
    @POST("device/register")
    Call<Void> registerDeviceToken(@Body RegisterDeviceTokenRequest request);
    @PUT("device/delete-this-token")
    Call<Void> deleteThisToken(@Body RegisterDeviceTokenRequest request);

}