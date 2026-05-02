package com.example.todoapp;

import static com.example.todoapp.ui.home.HomeFragment.isEditTask;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.todoapp.Models.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserDialog extends Dialog {
    public interface UserListener {
        void onUsersApplied(
            List<Integer> usersId
        );
        void onUsersClear();
    }

    private final UserListener listener;
    private LinearLayout userContainer;
    private Button btnOk, btnCancel;

    public List<Integer> idUser = new ArrayList<>();
    public List<Integer> selectedUser = new ArrayList<>();

    public void setSelectedUser(List<Integer> ids){
        selectedUser = ids;
    }

    public UserDialog(@NonNull Context context, UserListener listener) {
        super(context);
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.user_list_layout);

        // Инициализация элементов
        userContainer = findViewById(R.id.user_list_container);
        btnCancel = findViewById(R.id.btn_cancel);
        btnOk = findViewById(R.id.btn_ok);

        // Настройка окна
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
        }
        initUserList();

        // Кнопка сброса
//        btnClear.setOnClickListener(v -> {
//            resetAllFilters();
//            if (listener != null) {
//                listener.onFiltersCleared();
//            }
//        });
        btnCancel.setOnClickListener(v -> dismiss());
        // Кнопка применения
        btnOk.setOnClickListener(v -> {
            idUser = getSelectionUser();

            if (listener != null) {
                listener.onUsersApplied(
                        idUser
                );
                if(idUser.isEmpty())
                    listener.onUsersClear();
            }
            dismiss();
        });
    }
    private void initUserList() {
        try {
            ApiService apiService = RetrofitClient.getApiService(getContext());
            Call<List<User>> call = apiService.getAllUsers();

            call.enqueue(new Callback<List<User>>() {
                @Override
                public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<User> users = response.body();
                        for (User user : users) {
                            String userName = "";
                            if (user.getSurname() != null && !user.getSurname().isEmpty()) {
                                userName += user.getSurname() + " ";
                            }
                            if (user.getFirstName() != null && !user.getFirstName().isEmpty()) {
                                userName += user.getFirstName().trim().charAt(0) + ". ";
                            }
                            if (user.getLastName() != null && !user.getLastName().isEmpty()) {
                                userName += user.getLastName().trim().charAt(0) + ". ";
                            }
                            userName = userName.trim();

                            Log.d("userName", userName);
                            CheckBox checkBox = new CheckBox(getContext());
                            checkBox.setText(userName);
                            checkBox.setTag(user.getUserId());
                            checkBox.setTextColor(Color.rgb(0,0,0));
                            // Добавляем CheckBox в контейнер
                            userContainer.addView(checkBox);
                            if(isEditTask){
                                setSelectionUser(selectedUser);
                            }
                        }
                    } else {
                        showError("Ошибка при пользователей (метод)");
                        dismiss();
                    }
                }

                @Override
                public void onFailure(Call<List<User>> call, Throwable t) {
                    showError("Сетевая ошибка: " + t.getMessage());
                    dismiss();
                }
            });
        }
        catch (Exception exception){
            showError("Ошибка при пользователей (запрос)");
            dismiss();
        }
    }
    private void showError(String message) {
        Log.d("FUNC", message);
        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
    }
    private List<Integer> getSelectionUser (){
        List<Integer> selectedUserIds = new ArrayList<>(); // Список для ID отмеченных пользователей

        for (int i = 0; i < userContainer.getChildCount(); i++) {
            View child = userContainer.getChildAt(i);

            // Проверяем, является ли элемент CheckBox'ом
            if (child instanceof CheckBox) {
                CheckBox checkBox = (CheckBox) child;

                // Если CheckBox отмечен
                if (checkBox.isChecked()) {
                    // Получаем ID пользователя из тега
                    int userId = (int) checkBox.getTag();
                    selectedUserIds.add(userId);
                }
            }
        }
        return selectedUserIds;
    }
    public void setSelectionUser(List<Integer> selectedUser) {
        for (int i = 0; i < userContainer.getChildCount(); i++) {
            View child = userContainer.getChildAt(i);

            if (child instanceof CheckBox) {
                CheckBox checkBox = (CheckBox) child;
                int userId = (int) checkBox.getTag();

                // Ставим флажок, если ID есть в списке
                checkBox.setChecked(selectedUser.contains(userId));
            }
        }
    }


}
