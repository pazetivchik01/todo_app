package com.example.todoapp;

import android.app.Application;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todoapp.Models.LoginRequest;
import com.example.todoapp.Models.LoginResponse;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import org.mindrot.jbcrypt.BCrypt;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Auth_activity extends AppCompatActivity {

    TextInputEditText etlogin, etpassword;
    Button butLogin, butExit;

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
//            startActivity(new Intent(Auth_activity.this, MainActivity.class));
//            finish();

//            String login = etlogin.getText().toString();
//            String password = etpassword.getText().toString();
//
//
//            String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
//
//            LoginRequest loginRequest = new LoginRequest(login, hashedPassword);
//
//            ApiService apiService = RetrofitClient.getApiService();
//            Call<LoginResponse> call = apiService.loginUser(loginRequest);
//
//            call.enqueue(new Callback<LoginResponse>() {
//                @Override
//                public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
//                    if (response.isSuccessful()) {
//                        LoginResponse loginResponse = response.body();
//                        if (loginResponse != null && loginResponse.isSuccess()) {
//                            // Авторизация успешна, сохраняем токен
//                            String token = loginResponse.getToken();
//                            saveAuthToken(token);
//                            startActivity(new Intent(Auth_activity.this, MainActivity.class));
//                            Toast.makeText(Auth_activity.this, "Авторизация успешна", Toast.LENGTH_SHORT).show();
//                            finish();
//                        } else {
//                            Toast.makeText(Auth_activity.this, "Ошибка: " + loginResponse.getMessage(), Toast.LENGTH_SHORT).show();
//                        }
//                    } else {
//                        Toast.makeText(Auth_activity.this, "Ошибка сервера или не правильно указан пароль или логин", Toast.LENGTH_SHORT).show();
//                    }
//                }
//
//                @Override
//                public void onFailure(Call<LoginResponse> call, Throwable t) {
//                    Toast.makeText(Auth_activity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
//                }
//            });
//
//
//

                Intent intent = new Intent(Auth_activity.this, MainActivity.class);
                startActivity(intent);
                finish();
        });
    }
    private void saveAuthToken(String token) {
        SharedPreferences preferences = getSharedPreferences("auth", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("token", token);
        editor.apply();
    }
}