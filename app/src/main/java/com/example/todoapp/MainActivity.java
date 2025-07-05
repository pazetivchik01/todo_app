package com.example.todoapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.Menu;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.navigation.NavigationView;

import androidx.appcompat.app.AlertDialog;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todoapp.databinding.ActivityMainBinding;

import java.util.Objects;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity implements FilterDialog.FilterListener {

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
        if (item.getItemId() == R.id.action_filter) {
            FilterDialog dialog = new FilterDialog(this, this);
            dialog.show();
            return true;
        }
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
                        RetrofitClient.setAuthToken(null);
                        Intent intent = new Intent(MainActivity.this, Auth_activity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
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


    @Override
    public void onFiltersApplied(
            boolean important,
            boolean completed,
            boolean expired,
            boolean active,
            boolean planned,
            String selectedStaff,
            String startDate,
            String endDate
    ) {
        // Применяем фильтры
        StringBuilder filters = new StringBuilder("Применены фильтры:\n");
        if (important) filters.append("• Важные\n");
        if (completed) filters.append("• Выполненные\n");
        if (expired) filters.append("• Просроченные\n");
        if (active) filters.append("• В работе\n");
        if (planned) filters.append("• Запланированные\n");
        filters.append("Сотрудник: ").append(selectedStaff).append("\n");
        filters.append("Период: ").append(startDate).append(" - ").append(endDate);

        Toast.makeText(this, filters.toString(), Toast.LENGTH_LONG).show();

        // Здесь можно обновить список задач с учетом фильтров
    }

    @Override
    public void onFiltersCleared() {
        // Сброс фильтров
        Toast.makeText(this, "Фильтры сброшены", Toast.LENGTH_SHORT).show();

        // Здесь можно обновить список задач (показать все)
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
}