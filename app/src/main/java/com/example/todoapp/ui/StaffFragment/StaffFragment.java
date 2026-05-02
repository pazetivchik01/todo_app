package com.example.todoapp.ui.StaffFragment;

import static android.content.Context.MODE_PRIVATE;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.todoapp.ApiService;
import com.example.todoapp.Auth_activity;
import com.example.todoapp.MainActivity;
import com.example.todoapp.Models.StaffRequest;
import com.example.todoapp.Models.StaffResponse;
import com.example.todoapp.Models.User;
import com.example.todoapp.R;
import com.example.todoapp.RetrofitClient;
import com.example.todoapp.StaffDialog;
import com.example.todoapp.databinding.ActivityMainBinding;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.List;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class StaffFragment extends Fragment implements StaffDialog.StaffListener {


    private static final int MENU_VIEW_DELETED_ID = 1001;
    private boolean filterEnabled = false;
    private LinearLayout container;

    public static boolean isEditStaff = false;

    public StaffFragment() {
    }

    public static StaffFragment newInstance() {
        return new StaffFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);

        MenuItem deletedViewItem = menu.findItem(MENU_VIEW_DELETED_ID);
        if (deletedViewItem == null) {
            deletedViewItem = menu.add(Menu.NONE, MENU_VIEW_DELETED_ID, Menu.NONE, "Показать удалённых");
        }

        deletedViewItem.setCheckable(true);
        deletedViewItem.setChecked(filterEnabled);
        deletedViewItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
    }
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == MENU_VIEW_DELETED_ID) {
            boolean newState = !item.isChecked();
            item.setChecked(newState);
            filterEnabled = newState;

            if (filterEnabled) {
                loadUsers();
            } else {
                loadUsers();
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_staff, container, false);
        this.container = view.findViewById(R.id.staff_cards_container);
        Button btnAddStaff = view.findViewById(R.id.add_staff);
        com.example.todoapp.databinding.ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());

        btnAddStaff.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                StaffDialog dialog = new StaffDialog(requireContext(), StaffFragment.this);
                isEditStaff = false;
                dialog.show();
            }
        });
        loadUsers();
        SwipeRefreshLayout swipeRefreshLayout = view.findViewById(R.id.refreshCicrleStaff);
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                loadUsers();
                swipeRefreshLayout.setRefreshing(false);
            }

        });
        return view;
    }

    private void loadUsers() {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {


        if(container != null)
            container.removeAllViews();
        ApiService apiService = RetrofitClient.getApiService(getContext());
        Call<List<User>> call = apiService.getAllUsers();

        call.enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {


                if (response.isSuccessful() && response.body() != null) {
                    showUsers(response.body());
                } else {
                    if(response.code() == 405 || response.code() == 403)
                        showError("Доступ к запрвшиваему ресурсу запрещён");
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                showError("Сетевая ошибка: " + t.getMessage());
                logoutAndShowAuth();
            }
        });
            }
        });
    }
    private void showUsers(List<User> users) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {


        LayoutInflater inflater = LayoutInflater.from(getContext());

        for (User user : users) {

            View userView = inflater.inflate(R.layout.staff_card, container, false);

            if (!filterEnabled) {
                if (user.getDeletedAt() != null)
                    continue;
            } else {
                if (user.getDeletedAt() != null)
                    userView.setBackgroundColor(Color.GRAY);
            }

            TextView tvName = userView.findViewById(R.id.tv_name_staff);
            TextView tvRole = userView.findViewById(R.id.role);
            TextView tvLogin = userView.findViewById(R.id.login);

            tvName.setText(user.getSurname() + " " + user.getFirstName() + " " + user.getLastName());
            tvRole.setText("Роль — " + user.getRole());
            tvLogin.setText("Логин — " + user.getLogin());

            container.addView(userView);

            // Добавляем разделитель (кроме последнего элемента)
            if (users.indexOf(user) < users.size() - 1) {
                View divider = new View(getContext());
                divider.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        1
                ));
                divider.setBackgroundColor(Color.LTGRAY);
                container.addView(divider);
            }
            if (user.getDeletedAt() == null) {
                userView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        StaffDialog dialog = new StaffDialog(requireContext(), StaffFragment.this);
                        dialog.show();
                        isEditStaff = true;
                        dialog.btnDelete.setVisibility(View.VISIBLE);
                        dialog.etPass.setErrorEnabled(false);
                        dialog.setTitleText("Редактирование");
                        dialog.setConfirmButtonText("Сохранить");
                        dialog.setEtName(user.getFirstName());
                        dialog.setEtSurname(user.getSurname());
                        dialog.setEtThirdName(user.getLastName());
                        if (Objects.equals(user.getRole(), "admin"))
                            dialog.roleSpinner.setSelectedIndex(2);
                        if (Objects.equals(user.getRole(), "manager"))
                            dialog.roleSpinner.setSelectedIndex(1);
                        if (Objects.equals(user.getRole(), "worker"))
                            dialog.roleSpinner.setSelectedIndex(0);
                        dialog.setEtLogin(user.getLogin());
                        dialog.setUserid(user.getUserId());
                        dialog.etPassword.setHint("Пустое - без изменений");
                    }
                });
            } else if(user.getDeletedAt() != null){
                userView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        new AlertDialog.Builder(getContext())
                                .setTitle("Разблокировка пользователя")
                                .setMessage("Вы действительно желаете разблокировать пользователя?")
                                .setPositiveButton("Да", (dialog, which) -> {
                                    ApiService apiService = RetrofitClient.getApiService(getContext());
                                    StaffRequest request = new StaffRequest(user.getUserId());
                                    Call<StaffResponse> call = apiService.softDeleteUser(request);
                                    call.enqueue(new Callback<StaffResponse>() {
                                        @Override
                                        public void onResponse(Call<StaffResponse> call, Response<StaffResponse> response) {
                                            if (response.isSuccessful()) {
                                                StaffResponse staffResponse = response.body();
                                                if (staffResponse != null && response.code() == 200) {

                                                    Toast.makeText(requireContext(), "Сотрудник " +
                                                            staffResponse.getSurname() + " " +
                                                            staffResponse.getFirstName() +
                                                            " возвращён", Toast.LENGTH_SHORT).show();

                                                } else {
                                                    Toast.makeText(requireContext(),
                                                            "Ошибка: " + staffResponse.getMessage(),
                                                            Toast.LENGTH_SHORT).show();
                                                }
                                                loadUsers();
                                            } else {
                                                if (response.code() == 405) {
                                                    showError("Method is not allowed");
                                                }
                                                String errorMessage = "Ошибка при востановлении данных сотрудника"; // Сообщение по умолчанию

                                                if (response.errorBody() != null) {
                                                    try {
                                                        JsonObject errorJson = new JsonParser().parse(response.errorBody().string()).getAsJsonObject();
                                                        if (errorJson.has("Message")) {
                                                            errorMessage = errorJson.get("Message").getAsString();
                                                        }
                                                    } catch (Exception e) {
                                                        Log.e("API_ERROR", "Ошибка парсинга ответа", e);
                                                    }
                                                }
                                                loadUsers();
                                                showError(errorMessage);
                                            }
                                        }

                                        @Override
                                        public void onFailure(Call<StaffResponse> call, Throwable t) {
                                            Log.e("API", t.getMessage());
                                            Snackbar.make(getView(), t.getMessage(), Snackbar.LENGTH_LONG)
                                                    .setAction("Action", null)
                                                    .show();
                                            logoutAndShowAuth();
                                        }
                                    });
                                })
                                .setNegativeButton("Нет", null)
                                .show();

                    }
                });
            }
        }


        if (users.isEmpty()) {
            TextView emptyView = new TextView(getContext());
            emptyView.setText("Нет данных для отображения");
            emptyView.setGravity(Gravity.CENTER);
            container.addView(emptyView);
        }
            }
        });
    }
    private void showError(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onOptionsApplied(String surname, String firstName,
                                 String thirdName, String role,
                                 String login, String password, int userId) {
        ApiService apiService = RetrofitClient.getApiService(getContext());
        if(isEditStaff) {
            StaffRequest request = new StaffRequest(userId, surname.trim(),
                    firstName.trim(), thirdName.trim(), role, login.trim(), password.trim());
            Call<StaffResponse> call = apiService.updateUser(request);
            call.enqueue(new Callback<StaffResponse>() {
                @Override
                public void onResponse(Call<StaffResponse> call, Response<StaffResponse> response) {
                    StaffResponse staffResponse = response.body();
                    if (response.isSuccessful()) {
                        Snackbar.make(getView(), "Данные пользователя " +
                            staffResponse.getSurname() + " " +
                            staffResponse.getFirstName() + " успешно изменены",
                            Snackbar.LENGTH_LONG)
                            .setAction("Action", null)
                            .show();

                        } else {
                        Snackbar.make(getView(), "Ошибка: " + staffResponse.getMessage(),
                                        Snackbar.LENGTH_LONG)
                                .setAction("Action", null)
                                .show();


                        if (response.code() == 405) {
                            showError("Method is not allowed");
                        }
                        String errorMessage = "Ошибка при изменении данных сотрудника";

                        if (response.errorBody() != null) {
                            try {
                                JsonObject errorJson = new JsonParser().parse(response.errorBody().string()).getAsJsonObject();
                                if (errorJson.has("Message")) {
                                    errorMessage = errorJson.get("Message").getAsString();
                                }
                            } catch (Exception e) {
                                Log.e("API_ERROR", "Ошибка парсинга ответа", e);
                            }
                        }
                        showError(errorMessage);
                    }
                        loadUsers();
                    }


                @Override
                public void onFailure(Call<StaffResponse> call, Throwable t) {
                    Log.e("API", t.getMessage());
                    Snackbar.make(getView(), t.getMessage(), Snackbar.LENGTH_LONG)
                            .setAction("Action", null)
                            .show();
                    logoutAndShowAuth();
                }
            });
        }
        else {
            StaffRequest request = new StaffRequest(surname.trim(), firstName.trim(), thirdName.trim(), role, login.trim(), password.trim());
            Call<StaffResponse> call = apiService.createUser(request);
            call.enqueue(new Callback<StaffResponse>() {
                @Override
                public void onResponse(Call<StaffResponse> call, Response<StaffResponse> response) {
                    if (response.isSuccessful()) {
                        StaffResponse staffResponse = response.body();
                        if (staffResponse != null && response.code() == 201) {

                            Snackbar.make(getView(), "Пользователь " +
                                                    staffResponse.getSurname() + " " +
                                                    staffResponse.getFirstName() + " успешно добавлен",
                                            Snackbar.LENGTH_LONG)
                                    .setAction("Action", null)
                                    .show();
                            loadUsers();
                        } else {
                            Toast.makeText(requireContext(),
                                    "Ошибка: " + staffResponse.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        if (response.code() == 405 || response.code() == 403) {
                            showError("Доступ к данной функции запрещён");
                        }
                        String errorMessage = "Ошибка при добавлении сотрудника"; // Сообщение по умолчанию

                        if (response.errorBody() != null) {
                            // Пытаемся распарсить ошибку
                            try {
                                JsonObject errorJson = new JsonParser().parse(response.errorBody().string()).getAsJsonObject();
                                if (errorJson.has("Message")) {
                                    errorMessage = errorJson.get("Message").getAsString();
                                }
                            } catch (Exception e) {
                                Log.e("API_ERROR", "Ошибка парсинга ответа", e);
                            }
                        }
                        showError(errorMessage);
                    }
                }

                @Override
                public void onFailure(Call<StaffResponse> call, Throwable t) {
                    Log.e("API", t.getMessage());
                    Snackbar.make(getView(), t.getMessage(), Snackbar.LENGTH_LONG)
                            .setAction("Action", null)
                            .show();
                    logoutAndShowAuth();
                }
            });
        }
   }
    @Override
    public void onSoftDelete(int id) {
        ApiService apiService = RetrofitClient.getApiService(getContext());
        StaffRequest request = new StaffRequest(id);
        Call<StaffResponse> call = apiService.softDeleteUser(request);
        call.enqueue(new Callback<StaffResponse>() {
            @Override
            public void onResponse(Call<StaffResponse> call, Response<StaffResponse> response) {
                if (response.isSuccessful()) {
                    StaffResponse staffResponse = response.body();
                    if (staffResponse != null && response.code() == 200) {

                        Toast.makeText(requireContext(), "Сотрудник " +
                                staffResponse.getSurname() + " " +
                                staffResponse.getFirstName() +
                                " удалён", Toast.LENGTH_SHORT).show();
                        loadUsers();
                    } else {
                        Toast.makeText(requireContext(),
                                "Ошибка: " + staffResponse.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    if (response.code() == 405) {
                        showError("Method is not allowed");
                    }
                    String errorMessage = "Ошибка при удалении сотрудника"; // Сообщение по умолчанию

                    if (response.errorBody() != null) {
                        // Пытаемся распарсить ошибку
                        try {
                            JsonObject errorJson = new JsonParser().parse(response.errorBody().string()).getAsJsonObject();
                            if (errorJson.has("Message")) {
                                errorMessage = errorJson.get("Message").getAsString();
                            }
                        } catch (Exception e) {
                            Log.e("API_ERROR", "Ошибка парсинга ответа", e);
                        }
                    }
                    showError(errorMessage);
                }
            }

            @Override
            public void onFailure(Call<StaffResponse> call, Throwable t) {
                Log.e("API", t.getMessage());
                Snackbar.make(getView(), t.getMessage(), Snackbar.LENGTH_LONG)
                        .setAction("Action", null)
                        .show();
                logoutAndShowAuth();
            }
        });
    }
    public void logoutAndShowAuth() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("auth", MODE_PRIVATE);
        prefs.edit().clear().apply();
        RetrofitClient.setAuthToken(null);
        Intent intent = new Intent(getContext(), Auth_activity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        getActivity().finish();
    }
}
