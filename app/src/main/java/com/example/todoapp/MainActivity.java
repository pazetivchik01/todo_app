package com.example.todoapp;

import static java.security.AccessController.getContext;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.Menu;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.navigation.NavigationView;

import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todoapp.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity implements FilterDialog.FilterListener {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;
    boolean isLoggedIn;
    private Button filterBut;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        is_login();

        binding = ActivityMainBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());

        setSupportActionBar(binding.appBarMain.toolbar);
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
                R.id.nav_home, R.id.nav_gallery, R.id.nav_slideshow, R.id.nav_test)
                .setOpenableLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);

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
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        isLoggedIn = prefs.getBoolean("is_logged_in", false);
        if (!isLoggedIn) {
            Intent auth = new Intent(MainActivity.this, Auth_activity.class);
            auth.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(auth);
        }
    }
}