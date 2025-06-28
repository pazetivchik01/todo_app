package com.example.todoapp.ui.home;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.todoapp.ApiService;
import com.example.todoapp.CardGenerator;
import com.example.todoapp.Models.Task;
import com.example.todoapp.R;
import com.example.todoapp.RetrofitClient;
import com.example.todoapp.databinding.FragmentHomeBinding;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {
    private LinearLayout cardsContainer;
    private FragmentHomeBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        cardsContainer = binding.cardsContainer;
        loadCreatedByUserTasks();
        return binding.getRoot();
    }
    private void loadCreatedByUserTasks() {
        if (cardsContainer != null) {
            cardsContainer.removeAllViews();
        }
        ApiService apiService = RetrofitClient.getApiService();
        Call<List<Task>> call = apiService.getCreatedByUserTasks();

        call.enqueue(new Callback<List<Task>>() {
            @Override
            public void onResponse(Call<List<Task>> call, Response<List<Task>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    showTasks(response.body());
                } else {
                    showError(response.errorBody() != null ? response.errorBody().toString() : "Ошибка сервера");
                }
            }

            @Override
            public void onFailure(Call<List<Task>> call, Throwable t) {
                showError("Сетевая ошибка: " + t.getMessage());
            }
        });
    }
    private void showTasks(List<Task> tasks) {
        try {
            LayoutInflater inflater = LayoutInflater.from(getContext());
            cardsContainer.removeAllViews(); // Очищаем перед заполнением

            for (Task task : tasks) {
                View taskView = inflater.inflate(R.layout.card_layout, cardsContainer, false);
                TextView tvTitle = taskView.findViewById(R.id.tv_title);
                ImageView isImportant = taskView.findViewById(R.id.is_important);
                TextView tvStartDate = taskView.findViewById(R.id.tv_date_start);
                TextView tvEndDate = taskView.findViewById(R.id.tv_date_end);
                Button btnStatus = taskView.findViewById(R.id.statusBut);
                TextView countPerson = taskView.findViewById(R.id.count_person);

                tvTitle.setText(task.getTitle());
                isImportant.setVisibility(task.isImportant() ? View.VISIBLE : View.GONE);

                SimpleDateFormat sdfInput = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                SimpleDateFormat sdfOutput = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
                try {
                    Date date = sdfInput.parse(task.getStartDate());
                    tvStartDate.setText(sdfOutput.format(date));
                    date = sdfInput.parse(task.getDueDate());
                    tvEndDate.setText(sdfOutput.format(date));
                } catch (ParseException exception) {
                    showError("Ошибка преобразования даты " + exception.getMessage());
                }

                // status и completed_at берутся из вашей модели Task
                boolean isCompleted = task.isConfirmed();
                String status = getTaskStatus(task.getStartDate(), task.getDueDate(), isCompleted);
                btnStatus.setText(status);

                countPerson.setText(String.valueOf(task.getAssignments().size()));

                // Добавляем разделитель, если это не последний элемент
                if (tasks.indexOf(task) < tasks.size() - 1) {
                    View divider = new View(getContext());
                    divider.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            1
                    ));
                    divider.setBackgroundColor(Color.LTGRAY);
                    cardsContainer.addView(divider);
                }
                // Оставляем клик пустым или убираем совсем, если не нужен
                // taskView.setOnClickListener(v -> {}); // если нужен пустой обработчик
                cardsContainer.addView(taskView);

            }

            if (tasks.isEmpty()) {
                TextView emptyView = new TextView(getContext());
                emptyView.setText("Нет данных для отображения");
                emptyView.setGravity(Gravity.CENTER);
                cardsContainer.addView(emptyView);
            }
        } catch (Exception exception) {
            showError(exception.getMessage());
        }
    }
    private String getTaskStatus(String startDateStr, String dueDateStr, boolean isCompleted) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Date startDate, dueDate, currentDate = new Date();

        try {
            // Парсим только дату, без времени (если приходят строки вида "2025-06-01T00:00:00")
            startDate = sdf.parse(startDateStr.split("T")[0]);
            dueDate = sdf.parse(dueDateStr.split("T")[0]);
        } catch (ParseException e) {
            return "Ошибка даты";
        }

        if (isCompleted) {
            return "Выполнена";
        }
        if (currentDate.after(dueDate)) {
            return "Просрочена";
        }
        if ((currentDate.after(startDate) || currentDate.equals(startDate)) && currentDate.before(dueDate)) {
            return "В работе";
        }
        if (currentDate.before(startDate)) {
            return "Запланирована";
        }
        return "Неизвестно";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
    private void showError(String message) {
        Log.d("FUNC", message);
        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
    }
}