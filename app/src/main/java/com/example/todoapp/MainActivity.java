package com.example.todoapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.Menu;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.google.android.material.navigation.NavigationView;

import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todoapp.databinding.ActivityMainBinding;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity implements FilterDialog.FilterListener {

    private AppBarConfiguration mAppBarConfiguration;
    boolean isLoggedIn;
    private Button filterBut;
    public Retrofit retrofit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

//        init_retrofit();

//        is_login();

        com.example.todoapp.databinding.ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());

        setSupportActionBar(binding.appBarMain.toolbar);

        binding.appBarMain.fab.setImageDrawable(getDrawable(R.drawable.refresh));
        binding.appBarMain.fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
//                        .setAction("Action", null)
//                        .setAnchorView(R.id.fab).show();
                LinearLayout cardsContainer = findViewById(R.id.cards_container);
                CardGenerator.createCompetitorAnalysisCard(MainActivity.this, cardsContainer);
            }
        });
        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_task, R.id.nav_home, R.id.nav_statistics, R.id.nav_staff)
                .setOpenableLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);

    }

    private void init_retrofit() {
        retrofit = new Retrofit.Builder()
                .baseUrl("http://192.167.1.4:5131/api/") //Базовая часть адреса
                .addConverterFactory(GsonConverterFactory.create()) //Конвертер, необходимый для преобразования JSON'а в объекты
                .build();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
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
        return super.onOptionsItemSelected(item);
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

        if (token != null) { // create check func
            // Пользователь авторизован
            startActivity(new Intent(this, MainActivity.class));
        } else {
            // Нужна авторизация
            startActivity(new Intent(this, Auth_activity.class));
        }
        finish();
    }
}