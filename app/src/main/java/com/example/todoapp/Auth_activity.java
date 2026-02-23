package com.example.todoapp;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todoapp.Models.LoginRequest;
import com.example.todoapp.Models.LoginResponse;
import com.example.todoapp.Models.RegisterDeviceTokenRequest;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Auth_activity extends AppCompatActivity {

    TextInputEditText etlogin, etpassword;
    CheckBox save_me;
    Button butLogin, butExit, butSettings;
    Call<LoginResponse> call;
    private boolean isAutoLoginAttempt = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.auth_activity);
        etlogin = findViewById(R.id.LoginField);
        etpassword = findViewById(R.id.PasswordField);
        butLogin = findViewById(R.id.loginButton);
        butExit = findViewById(R.id.exitButton);
        save_me = findViewById(R.id.save_me);
        butSettings = findViewById(R.id.settingsButton);

        // Восстановление состояния чекбокса
        restoreCheckboxState();

        // Попытка автоматического входа
        attemptAutoLogin();

        butExit.setOnClickListener(v -> finish());

        butLogin.setOnClickListener(v -> {
            if (validateInput()) return;
            performManualLogin();
        });

        butSettings.setOnClickListener(v -> {
            Intent settings = new Intent(Auth_activity.this, SettingsActivity.class);
            startActivity(settings);
        });
    }

    private void restoreCheckboxState() {
        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
        save_me.setChecked(prefs.getBoolean("saveThis", false));
    }

    private void attemptAutoLogin() {
        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
        boolean shouldRemember = prefs.getBoolean("saveThis", false);
        String savedLogin = prefs.getString("login", "");
        String savedPassword = prefs.getString("password", "");

        if (shouldRemember && !savedLogin.isEmpty() && !savedPassword.isEmpty()) {
            isAutoLoginAttempt = true;
            login(savedLogin, savedPassword, true);
        }
    }

    private boolean validateInput() {
        if (Objects.requireNonNull(etlogin.getText()).toString().isEmpty() ||
                Objects.requireNonNull(etpassword.getText()).toString().isEmpty()) {
            showError("Введите данные для входа");
            return true;
        }
        return false;
    }

    private void performManualLogin() {
        String login = etlogin.getText().toString();
        String password = etpassword.getText().toString();
        login(login, password, false);
    }

    private void login(String login, String password, boolean isAutoLogin) {
        LoginRequest loginRequest = new LoginRequest(login.trim(), password.trim());
        if(!RetrofitClient.checkHost(Auth_activity.this)) {
            showError("Хост не найден, укажите его в настройках");
            return;
        }

        ApiService apiService = RetrofitClient.getApiService(this);
        call = apiService.loginUser(loginRequest);


        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                LoginResponse loginResponse = response.body();
                if (response.isSuccessful() && response.body() != null) {
                    handleLoginSuccess(response.body(), isAutoLogin,
                            loginResponse.getUser().getFirstName(),
                            loginResponse.getUser().getLastName());

                } else {
                    if(response.code() == 400)
                        handleLoginError(response, isAutoLogin);
                    handleLoginError(response, isAutoLogin);
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                handleNetworkError(t, isAutoLogin);
            }
        });
    }

    private void handleLoginSuccess(LoginResponse response, boolean isAutoLogin,
                                    String firstName, String lastName) {
        saveAuthData(response.getToken(), response.getUser().getUserId(),
                response.getUser().getRole());
        if (isAutoLoginAttempt) {
            isAutoLoginAttempt = false;
        }
        deleteThisFCMToken();
        registerFcmToken(firstName, lastName);

    }
    private void deleteThisFCMToken(){
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(new OnCompleteListener<String>() {
                    @Override
                    public void onComplete(@NonNull Task<String> task) {
                        if (!task.isSuccessful()) {
                            Log.w("FCM", "Получение FCM токена не удалось", task.getException());
                            return;
                        }
                        String token = task.getResult();
                        ApiService apiService = RetrofitClient.getApiService(Auth_activity.this);
                        RegisterDeviceTokenRequest request = new RegisterDeviceTokenRequest();
                        request.deviceToken = token;
                        String manufacturer = Build.MANUFACTURER;
                        String model = Build.MODEL;
                        String androidId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
                        request.deviceType = (model.startsWith(manufacturer) ? model : manufacturer + " " + model) + " " + androidId;
                        Call<Void> call = apiService.deleteThisToken(request);
                        call.enqueue(new Callback<Void>() {
                            @Override
                            public void onResponse(Call<Void> call, Response<Void> response) {
                                if (response.isSuccessful()) {
                                } else {
                                    showError("Ошибка при входе (FCM токен)");
                                }
                            }
                            @Override
                            public void onFailure(Call<Void> call, Throwable t) {
                                showError("Ошибка при удалении токена (сеть)");
                            }
                        });
                    }
                });
    }
    private void saveAuthData(String token, int userId, String role) {
        saveAuthToken(token);
        saveId(userId);
        saveRole(role);

        // Сохранение данных для авто-входа только при ручном входе с флажком
        if (!isAutoLoginAttempt && save_me.isChecked()) {
            saveLoginPass(
                    etlogin.getText().toString().trim(),
                    etpassword.getText().toString().trim(),
                    true
            );
        }
    }
    private void handleLoginError(Response<LoginResponse> response, boolean isAutoLogin) {
        String errorMessage = "Неверный логин или пароль";

        if (isAutoLogin) {
            showError("Автоматический вход не удался. Войдите вручную");
            clearAutoLoginData();
        } else {
            try {
                if (response.errorBody() != null) {
                    JsonObject errorJson = new JsonParser().parse(response.errorBody().string()).getAsJsonObject();
                    if (errorJson.has("message")) {
                        errorMessage = errorJson.get("message").getAsString();
                    }
                }
            } catch (Exception e) {
                Log.e("API_ERROR", "Ошибка парсинга ответа", e);
            }
            showError(errorMessage);
        }
    }

    private void handleNetworkError(Throwable t, boolean isAutoLogin) {
        if (isAutoLogin) {
            showError("Ошибка сети при автоматическом входе");
            clearAutoLoginData();
        } else {
            Toast.makeText(Auth_activity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    private void registerFcmToken(String firstName, String lastName) {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(new OnCompleteListener<String>() {
                    @Override
                    public void onComplete(@NonNull Task<String> task) {
                        if (!task.isSuccessful()) {
                            Log.w("FCM", "Получение FCM токена не удалось", task.getException());
                            return;
                        }
                        String token = task.getResult();
                        sendTokenToServer(token, firstName, lastName);
                        Log.d("FCM", "FCM Registration Token: " + token);
                    }
                });
    }

    private void sendTokenToServer(String token, String firstName, String lastName) {
        ApiService apiService = RetrofitClient.getApiService(this);
        RegisterDeviceTokenRequest request = new RegisterDeviceTokenRequest();
        request.deviceToken = token;
        String manufacturer = Build.MANUFACTURER;
        String model = Build.MODEL;
        String androidId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        request.deviceType = (model.startsWith(manufacturer) ? model : manufacturer + " " + model) + " " + androidId;
        Call<Void> call = apiService.registerDeviceToken(request);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Log.d("FCM", "Токен устройства успешно принят");
                    startMainActivity(firstName, lastName);
                    showError("Авторизация успешна");
                } else {
                    if (response.code() == 409) {
                        Log.e("FCM", "Ошибка: данный FCM токен уже зарегистрирован");
                        showError("Токен устройства уже зарегистрирован. Вход запрещён.");
                        return;
                    }
                    if (response.code() == 500) {
                        Log.e("FCM", "Ошибка сервера 500");
                        showError("Ошибка сервера. Попробуйте позже.");
                    }
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e("FCM", "Ошибка сети при регистрации токена", t);
            }
        });
    }


    private void clearAutoLoginData() {
        saveLoginPass("", "", false);
        save_me.setChecked(false);
    }

    private void startMainActivity(String firstName, String lastName) {
        Intent intent = new Intent(Auth_activity.this, MainActivity.class);
        intent.putExtra("user_name", firstName + " " + lastName);
        startActivity(intent);

        finish();
    }

    private void saveId(int id) {
        SharedPreferences.Editor editor = getAuthPrefs().edit();
        editor.putString("id", String.valueOf(id));
        editor.apply();
    }
    private void saveRole(String role) {
        SharedPreferences.Editor editor = getAuthPrefs().edit();
        editor.putString("user_role", String.valueOf(role));
        editor.apply();
    }

    private void saveAuthToken(String token) {
        RetrofitClient.setAuthToken(token);
        SharedPreferences.Editor editor = getAuthPrefs().edit();
        editor.putString("token", token);
        editor.apply();
    }

    private void saveLoginPass(String login, String password, boolean saveThis) {
        SharedPreferences.Editor editor = getAuthPrefs().edit();
        editor.putString("login", login);
        editor.putString("password", password);
        editor.putBoolean("saveThis", saveThis);
        editor.apply();
    }

    private SharedPreferences getAuthPrefs() {
        return getSharedPreferences("auth", MODE_PRIVATE);
    }

    private void showError(String message) {
        runOnUiThread(() ->
                Toast.makeText(Auth_activity.this, message, Toast.LENGTH_SHORT).show()
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (call != null) call.cancel();
    }
}
