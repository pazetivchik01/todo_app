package com.example.todoapp;

import android.app.Application;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todoapp.Models.LoginRequest;
import com.example.todoapp.Models.LoginResponse;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Auth_activity extends AppCompatActivity {

    TextInputEditText etlogin, etpassword;
    Button butLogin, butExit;
    Call<LoginResponse> call;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.auth_activity);
        etlogin = findViewById(R.id.LoginField);
        etpassword = findViewById(R.id.PasswordField);
        butLogin = findViewById(R.id.loginButton);
        butExit = findViewById(R.id.exitButton);

        butExit.setOnClickListener(v -> {
            finish();
        });
        butLogin.setOnClickListener(v -> {
            String login = etlogin.getText().toString();
            String password = etpassword.getText().toString();
            LoginRequest loginRequest = new LoginRequest(login, password);

            ApiService apiService = RetrofitClient.getApiService();
            call = apiService.loginUser(loginRequest);

            call.enqueue(new Callback<LoginResponse>() {
                @Override
                public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                    if (response.isSuccessful()) {
                        LoginResponse loginResponse = response.body();
                        if (loginResponse != null && response.code() == 200) {
                            // Авторизация успешна, сохраняем токен
                            String token = loginResponse.getToken();
                            int id = loginResponse.getUser().getUserId();
                            saveId(id);
                            saveAuthToken(token);
                            Toast.makeText(Auth_activity.this, "Авторизация успешна", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(Auth_activity.this, MainActivity.class);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(Auth_activity.this, "Ошибка: " + loginResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        String errorMessage = "Неверный логин или пароль"; // Сообщение по умолчанию

                        if (response.errorBody() != null) {
                            // Пытаемся распарсить ошибку
                            try {
                                JsonObject errorJson = new JsonParser().parse(response.errorBody().string()).getAsJsonObject();
                                if (errorJson.has("message")) {
                                    errorMessage = errorJson.get("message").getAsString();
                                }
                            } catch (Exception e) {
                                Log.e("API_ERROR", "Ошибка парсинга ответа", e);
                            }
                        }
                        showError(errorMessage);
                    }
                }

                @Override
                public void onFailure(Call<LoginResponse> call, Throwable t) {
                    Toast.makeText(Auth_activity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });





        });
    }

    private void saveId(int id) {
        SharedPreferences preferences = getSharedPreferences("auth", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("id", String.valueOf(id));
        editor.apply();
    }

    private void showError(String message) {
        runOnUiThread(() ->
                Toast.makeText(Auth_activity.this, message, Toast.LENGTH_SHORT).show()
        );
    }
    private void saveAuthToken(String token) {
        RetrofitClient.setAuthToken(token);
        SharedPreferences preferences = getSharedPreferences("auth", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("token", token);
        editor.apply();
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (call != null) {
            call.cancel(); // Отмена запроса
        }
    }
}