package com.example.todoapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SettingsActivity extends AppCompatActivity {


    Button saveButton, cancelButton;
    TextInputEditText HostField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);
        saveButton = findViewById(R.id.saveButton);
        cancelButton = findViewById(R.id.cancelButton);
        HostField = findViewById(R.id.HostField);
        cancelButton.setOnClickListener(v -> {
            finish();
        });

        saveButton.setOnClickListener(v -> {
            if(!Objects.requireNonNull(HostField.getText()).toString().isEmpty()) {
                String regex = "^https?://[a-zA-Z0-9.-]+:[0-9]+/api/$";
                Pattern pattern = Pattern.compile(regex);
                Matcher matcher = pattern.matcher(HostField.getText().toString());
                if(matcher.matches()) {
                    SharedPreferences sp = getApplicationContext().getSharedPreferences("ip", Context.MODE_PRIVATE);
                    SharedPreferences.Editor ed = sp.edit();
                    ed.putString("host", HostField.getText().toString());
                    ed.apply();
                    Toast.makeText(getApplicationContext(), "Хост добавлен", Toast.LENGTH_LONG).show();
                    finish();

                }
                else{
                    Toast.makeText(getApplicationContext(), "Адрес хоста не соответствует примеру", Toast.LENGTH_LONG).show();
                }
            }
            else {
                Toast.makeText(getApplicationContext(), "Пожалуйста введите адрес хоста", Toast.LENGTH_LONG).show();
            }
        });

    }
}