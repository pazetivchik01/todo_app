package com.example.todoapp.ui.Task;

import static android.content.Context.MODE_PRIVATE;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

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

import com.example.todoapp.ApiService;
import com.example.todoapp.Auth_activity;
import com.example.todoapp.MainActivity;
import com.example.todoapp.Models.Task;
import com.example.todoapp.R;
import com.example.todoapp.RetrofitClient;
import com.example.todoapp.databinding.FragmentHomeBinding;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class MyTaskFragment extends Fragment {

    private LinearLayout cardsContainer;
    View view;
    public int taskCount = 0;


    public static MyTaskFragment newInstance() {
        MyTaskFragment fragment = new MyTaskFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_personal_task, container, false);
        cardsContainer = view.findViewById(R.id.cards_container);
        loadMyTasks();

        SwipeRefreshLayout swipeRefreshLayout = view.findViewById(R.id.refreshCicrle);
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                loadMyTasks();
                swipeRefreshLayout.setRefreshing(false);
            }

        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.post(new Runnable() {
            @Override
            public void run() {
                if (getActivity() instanceof MainActivity) {
                    MainActivity mainActivity = (MainActivity) getActivity();
                    mainActivity.updateNavigationHeaderTaskCount(taskCount);
                }
            }
        });
    }
    private void loadMyTasks() {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if(cardsContainer != null){
                    cardsContainer.removeAllViews();
                }
                ApiService apiService = RetrofitClient.getApiService(getContext());
                Call<List<Task>> call = apiService.getAssignedTasks();

                call.enqueue(new Callback<List<Task>>() {
                    @Override
                    public void onResponse(Call<List<Task>> call, Response<List<Task>> response) {


                        if (response.isSuccessful() && response.body() != null) {
                            showTasks(response.body());
                        } else {
                            showCustomState("Ошибка при загрузке данных");
                            showError(response.errorBody().toString());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Task>> call, Throwable t) {
                        showError("Сетевая ошибка: " + t.getMessage());
                        logoutAndShowAuth();
                    }
                });
            }
        });


    }


    public MyTaskFragment() {
        // Required empty public constructor
    }


    private void showTasks(List<Task> tasks) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    LayoutInflater inflater = LayoutInflater.from(getContext());
                    int count = 0;
                    for (Task task : tasks) {

                        View taskView = inflater.inflate(R.layout.card_layout, cardsContainer, false);
                        TextView tvTitle = taskView.findViewById(R.id.tv_title);
                        ImageView isImportant = taskView.findViewById(R.id.is_important);
                        TextView tvStartDate = taskView.findViewById(R.id.tv_date_start);
                        TextView tvEndDate = taskView.findViewById(R.id.tv_date_end);
                        Button btnStatus = taskView.findViewById(R.id.statusBut);
                        TextView countPerson = taskView.findViewById(R.id.count_person);

                        tvTitle.setText(task.getTitle());
                        if (task.isImportant())
                            isImportant.setVisibility(View.VISIBLE);

                        SimpleDateFormat sdfInput = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                        SimpleDateFormat sdfOutput = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
                        try {
                            String startDateStr = task.getStartDate();
                            String dueDateStr = task.getDueDate();

                            Date date;
                            if (startDateStr != null && !startDateStr.isEmpty()) {
                                date = sdfInput.parse(startDateStr);
                            } else {
                                date = new Date(); // сегодняшняя дата
                            }
                            tvStartDate.setText(sdfOutput.format(date));

                            if (dueDateStr != null && !dueDateStr.isEmpty()) {
                                date = sdfInput.parse(dueDateStr);
                                tvEndDate.setText(sdfOutput.format(date));
                            } else {
                                tvEndDate.setText("нет");
                            }
                        } catch (ParseException exception) {
                            showError("Ошибка преобразования даты " + exception.getMessage());
                        }
                        if (Objects.requireNonNull(sdfInput.parse(task.getDueDate())).before(java.sql.Date.valueOf(String.valueOf(LocalDate.now())))) {
                            continue;
                        }
                        countPerson.setText(String.valueOf(task.getAssignments().size()));

                        if (task.isConfirmed() && !task.isStatus()) {
                            btnStatus.setText("На проверке");
                            btnStatus.setBackgroundColor(Color.rgb(255, 255, 0));
                            btnStatus.setTextColor(Color.BLACK);
                        }
                        else if (!task.isStatus()) {
                            btnStatus.setText("В работе");

                            if (tasks.indexOf(task) < tasks.size() - 1) {
                                View divider = new View(getContext());
                                divider.setLayoutParams(new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        1
                                ));
                                divider.setBackgroundColor(Color.LTGRAY);
                                cardsContainer.addView(divider);
                            }
                            taskView.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {

                                    showBottomSheet(task.getTaskId(), tvTitle.getText().toString(),
                                            task.getDescription(), task.isImportant(),
                                            tvStartDate.getText().toString(),
                                            tvEndDate.getText().toString(), task.getAssignments().size(),
                                            cardsContainer);
                                }
                            });
                        }
                        cardsContainer.addView(taskView);
                        count++;
                    }
                    taskCount = count;
                    onViewCreated(getView(), getArguments());


                    if (taskCount == 0) {
                        showCustomState("Нет данных для отображения");
                    }
                } catch (Exception exception) {
                    showError(exception.getMessage());
                }
            }
        });
    }
    private void showCustomState(String name) {
        TextView emptyView = new TextView(getContext());
        emptyView.setText(name);
        emptyView.setGravity(Gravity.CENTER);
        cardsContainer.addView(emptyView);
    }
    private void showBottomSheet(int taskId, String title, String description, boolean isImportnant,
                                 String startDate, String endDate,
            int personCount
            ,View cardView) {

        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext());
        View bottomSheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_layout, null);
        bottomSheetDialog.setContentView(bottomSheetView);

        // Настройка данных в Bottom Sheet (если нужно)
        TextView tvTitle = bottomSheetView.findViewById(R.id.tv_title);
        TextView tvDescription = bottomSheetView.findViewById(R.id.tv_description);
        TextView tvImportnant = bottomSheetView.findViewById(R.id.tv_status_importnant);
        TextView tvStartDate = bottomSheetView.findViewById(R.id.tv_start_date_task);
        TextView tvEndDate = bottomSheetView.findViewById(R.id.tv_end_date_task);
        TextView tvCountPerson = bottomSheetView.findViewById(R.id.tv_person_count);
        tvTitle.setText(title);
        tvDescription.setText(description);
        tvImportnant.setText("Степень важности задачи: " + (isImportnant? "Важная" : "Не важная" ));
        tvStartDate.setText(startDate);
        tvEndDate.setText(endDate);
        tvCountPerson.setText("Количество сотрудников учавствующих в задаче - " + String.valueOf(personCount));

        // Закрытие Bottom Sheet
        Button btnClose = bottomSheetView.findViewById(R.id.btnClose);
        Button btnComplete = bottomSheetView.findViewById(R.id.btnComplete);
        btnClose.setOnClickListener(v -> bottomSheetDialog.dismiss());
        btnComplete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
                builder.setMessage("Сдать задачу?")
                        .setPositiveButton("Да", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                sendTaskToReview(taskId);
                                bottomSheetDialog.dismiss();
                                loadMyTasks();
                            }
                        })
                        .setNegativeButton("Нет", null);
                builder.show();
            }
        });

        bottomSheetDialog.show();
    }
    public void showInfo(String info){
        Snackbar.make(getView(), info, Snackbar.LENGTH_LONG).show();
    }
    private void sendTaskToReview(int taskId){
        ApiService apiService = RetrofitClient.getApiService(getContext());
        Call<String> call = apiService.confirmedTask(taskId, true);
        call.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                if(response.isSuccessful()){
                    showInfo("Задача сдана на проверку");
                }
                else
                    showError("Ошибка при сдаче задачи на проверку (метод)");
            }

            @Override
            public void onFailure(Call<String> call, Throwable t) {
                showError("Ошибка при сдаче задачи на проверку (сеть)");
                logoutAndShowAuth();
            }
        });
    }
    private void showError(String message) {
        Log.d("FUNC", message);
        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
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