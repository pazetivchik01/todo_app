package com.example.todoapp;

import android.app.Application;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class Auth_activity extends AppCompatActivity {

    TextInputEditText login, password;
    Button butLogin, butExit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.auth_activity);
        login = findViewById(R.id.LoginField);
        password = findViewById(R.id.PasswordField);
        butLogin = findViewById(R.id.loginButton);
        butExit = findViewById(R.id.exitButton);

        butExit.setOnClickListener(v -> {
            finish();
        });
        butLogin.setOnClickListener(v -> {
                SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
                prefs.edit().putBoolean("is_logged_in", true).apply();
                Intent intent = new Intent(Auth_activity.this, MainActivity.class);
                startActivity(intent);
                finish();
        });
    }
}