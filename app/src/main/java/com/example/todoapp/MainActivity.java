package com.example.todoapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.MenuItem;
import android.view.Menu;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.example.todoapp.Models.RegisterDeviceTokenRequest;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.navigation.NavigationView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todoapp.databinding.ActivityMainBinding;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    public Retrofit retrofit;
    ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        init_retrofit();

        is_login();

        binding = ActivityMainBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());
        requestNotificationPermission();
        handleNotificationIntent(getIntent());
        setSupportActionBar(binding.appBarMain.toolbar);
        String userName = getIntent().getStringExtra("user_name");

        if (userName != null) {
            updateNavigationHeaderUserName(userName);
        }
        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;

//        mAppBarConfiguration = new AppBarConfiguration.Builder(
//                R.id.nav_task, R.id.nav_home, R.id.nav_statistics, R.id.nav_staff)
//                .setOpenableLayout(drawer)
//                .build();
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_task, R.id.nav_home, R.id.nav_staff)
                .setOpenableLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);
        setupNavigationMenu(navigationView);
    }

    private void handleNotificationIntent(Intent intent) {
        if (intent != null && intent.hasExtra("task_id")) {
            String taskId = intent.getStringExtra("task_id");
            Log.d("MainActivity", "Открыто из уведомления, task_id: " + taskId);


            NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
            navController.navigate(R.id.nav_home);
        }
    }

    private void setupNavigationMenu(NavigationView navigationView) {
        Menu menu = navigationView.getMenu();

        // Получаем роль пользователя
        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
        String userRole = prefs.getString("user_role", "user");

        // Скрываем/показываем пункты в зависимости от роли
        switch (userRole) {
            case "admin":
                // все
                break;
            case "manager":
                // все
                break;
            default:
                menu.findItem(R.id.nav_staff).setVisible(false);
                menu.findItem(R.id.nav_home).setVisible(false);
                break;
        }
    }
    private void init_retrofit() {
        retrofit = new Retrofit.Builder()
                .baseUrl(RetrofitClient.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.main, menu);

        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.exit) {
            finishAffinity();
            return true;
        }
        if (item.getItemId() == R.id.change_user) {
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Выход")
                    .setMessage("Вы действительно хотите сменить пользователя?")
                    .setPositiveButton("Да", (dialog, which) -> {
                        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
                        prefs.edit().clear().apply();

                        FirebaseMessaging.getInstance().getToken()
                                .addOnCompleteListener(new OnCompleteListener<String>() {
                                    @Override
                                    public void onComplete(@NonNull Task<String> task) {
                                        if (!task.isSuccessful()) {
                                            Log.w("FCM", "Получение FCM токена не удалось", task.getException());
                                            completeLogout(); // Пройти дальше даже при ошибке получения токена
                                            return;
                                        }
                                        String token = task.getResult();
                                        ApiService apiService = RetrofitClient.getApiService();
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
                                                    completeLogout();
                                                } else {
                                                    showError("Ошибка при смене пользователя (токен)");
                                                    completeLogout();
                                                }
                                            }
                                            @Override
                                            public void onFailure(Call<Void> call, Throwable t) {
                                                showError("Ошибка при удалении токена (сеть)");
                                                completeLogout();
                                            }
                                        });
                                    }
                                });
                    })
                    .setNegativeButton("Нет", null)
                    .show();
            return true;
        }


        return super.onOptionsItemSelected(item);
    }
    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        int currentDestinationId = Objects.requireNonNull(navController.getCurrentDestination()).getId();

        MenuItem item = menu.findItem(R.id.action_filter);
        item.setVisible(currentDestinationId == R.id.nav_home);
        return super.onPrepareOptionsMenu(menu);
    }

    private void completeLogout() {
        RetrofitClient.setAuthToken(null);
        Intent intent = new Intent(MainActivity.this, Auth_activity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // API 33+
            if (ContextCompat.checkSelfPermission(this,
                    android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        }
    }


    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
    private void is_login (){
        SharedPreferences preferences = getSharedPreferences("auth", MODE_PRIVATE);
        String token = preferences.getString("token", null);

        if (token == null) {
            // Пользователь авторизован
            startActivity(new Intent(this, Auth_activity.class));
            finish();
        }

    }

    public void updateNavigationHeaderTaskCount( int number) {
        if (binding == null || binding.navView == null) {
            Log.d("MainActivity", "Binding or NavigationView is null, skipping header update");
            return;
        }
        NavigationView navigationView = binding.navView;
        if (navigationView != null) {
            View headerView = navigationView.getHeaderView(0);
            TextView activeTaskView = headerView.findViewById(R.id.active_task);

            activeTaskView.setText("Количество активных задач: " + number);
        }
    }
    public void updateNavigationHeaderUserName(String userName) {
        if (binding == null || binding.navView == null) {
            Log.d("MainActivity", "Binding or NavigationView is null, skipping header update");
            return;
        }
        NavigationView navigationView = binding.navView;
        if (navigationView != null) {
            View headerView = navigationView.getHeaderView(0);
            TextView userNameView = headerView.findViewById(R.id.user_name);

            userNameView.setText(userName);
        }
    }
    private void showError(String message) {
        runOnUiThread(() ->
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show()
        );
    }
    public void logoutAndShowAuth() {
        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
        prefs.edit().clear().apply();
        RetrofitClient.setAuthToken(null);
        Intent intent = new Intent(this, Auth_activity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

}