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

import com.example.todoapp.ApiService;
import com.example.todoapp.ConfirmDialog;
import com.example.todoapp.Models.Task;
import com.example.todoapp.Models.TaskRequest;
import com.example.todoapp.Models.TaskResponse;
import com.example.todoapp.Models.User;
import com.example.todoapp.R;
import com.example.todoapp.RetrofitClient;
import com.example.todoapp.TaskDialog;
import com.example.todoapp.databinding.FragmentHomeBinding;
import com.google.android.material.snackbar.Snackbar;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment implements TaskDialog.TaskListener, ConfirmDialog.ConfirmListener {
    private LinearLayout cardsContainer;
    private FragmentHomeBinding binding;
    private Button btnAddTask, btnDeleteTask;
    public static boolean isEditTask = false;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        cardsContainer = binding.cardsContainer;
        btnAddTask = binding.addTask;

        btnAddTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isEditTask = false;
                TaskDialog taskDialog = new TaskDialog(requireContext(), HomeFragment.this);
                taskDialog.show();
            }
        });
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
                int taskId = task.getTaskId();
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
                        tvEndDate.setText("ошибка");
                    }
                } catch (ParseException exception) {
                    showError("Ошибка преобразования даты " + exception.getMessage());
                }


                boolean isCompleted = task.isConfirmed();
                if(task.isConfirmed() && !task.isStatus()){
                    btnStatus.setText("Требует подтверждения");
                    btnStatus.setBackgroundColor(Color.rgb(255,255,0));
                    btnStatus.setEnabled(true);
                    btnStatus.setTextColor(Color.BLACK);
                    btnStatus.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            List<User> users = new ArrayList<>();
                            ApiService apiService = RetrofitClient.getApiService();

                            // Подсчитываем количество запросов
                            int totalRequests = task.getAssignments().size();
                            int[] completedRequests = {0}; // Используем массив для изменения в callback

                            for(int i = 0; i < task.getAssignments().size(); i++){
                                List<Task.TaskAssignments> taskAssignments = task.getAssignments();
                                Call<User> call = apiService.getUserById(taskAssignments.get(i).userId);
                                call.enqueue(new Callback<User>() {
                                    @Override
                                    public void onResponse(Call<User> call, Response<User> response) {
                                        if(response.isSuccessful()){
                                            users.add(response.body());
                                        }

                                        // Увеличиваем счётчик завершённых запросов
                                        completedRequests[0]++;

                                        // Если все запросы завершены - показываем диалог
                                        if(completedRequests[0] == totalRequests) {
                                            showConfirmDialog(task, users);
                                        }
                                    }

                                    @Override
                                    public void onFailure(Call<User> call, Throwable t) {
                                        completedRequests[0]++;
                                        if(completedRequests[0] == totalRequests) {
                                            showConfirmDialog(task, users);
                                        }
                                        showError("Ошибка при загрузке пользователей (сеть)");
                                    }
                                });
                            }
                        }
                    });

                }
                else {
                    String status = getTaskStatus(task.getStartDate(), task.getDueDate(), isCompleted);
                    if(status.equals("Выполнена"))
                        btnStatus.setBackgroundColor(Color.rgb(69,216,191));
                    btnStatus.setText(status);
                }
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

                 taskView.setOnClickListener(v -> {
                     if(task.isStatus() || (task.isConfirmed() && !task.isStatus())){
                         showInfo("Эту задачу редактировать нельзя");
                         return;
                     }
                     TaskDialog taskDialog = new TaskDialog(requireContext(), this);
                     taskDialog.show();

                     isEditTask = true;
                     taskDialog.setTaskId(taskId);
                     taskDialog.setCardTitle("Редактирование задачи");
                     taskDialog.setTaskTitle(task.getTitle());
                     taskDialog.setTaskDescription(task.getDescription());
                     taskDialog.setTaskDescription(task.getDescription());
                     taskDialog.taskType = task.getTypeId();
                     taskDialog.btnDeleteTask.setVisibility(View.VISIBLE);
                     taskDialog.btnConfirm.setText("Сохранить");
                     taskDialog.setTaskAssignments(task.getAssignments());
                     taskDialog.setIsImportant(task.isImportant());

                     if(!task.getAssignments().isEmpty()) {
                         List<Integer> usersId = new ArrayList<>();
                         List<Task.TaskAssignments> taskAssignments = task.getAssignments();
                         for (int i = 0; i < task.getAssignments().size(); i++) {
                             usersId.add(taskAssignments.get(i).getUserId());
                         }
                         taskDialog.setSelectUser(usersId);
                     }

                     if(task.getStartDate() != null){
                         String pattern = "yyyy-MM-dd'T'HH:mm:ss";
                         try {
                             taskDialog.dateStart = stringToCalendar(task.getStartDate(), pattern);
                             taskDialog.setStartDate(stringToCalendar(task.getStartDate(), pattern));
                         } catch (ParseException e) {
                             throw new RuntimeException(e);
                         }
                     }
                     String p = "yyyy-MM-dd'T'HH:mm:ss";
                     try {
                         taskDialog.dateEnd = stringToCalendar(task.getDueDate(), p);
                         taskDialog.setEndDate(stringToCalendar(task.getDueDate(), p));
                     } catch (ParseException e) {
                         throw new RuntimeException(e);
                     }
                     if(task.getDueTime() != null){
                         String pattern = "HH:mm:ss";
                         try {
                             taskDialog.dateStart = stringToCalendar(task.getDueTime(), pattern);
                             taskDialog.setEndTime(stringToCalendar(task.getDueTime(), pattern));
                         } catch (ParseException e) {
                             throw new RuntimeException(e);
                         }
                     }
                     taskDialog.setStatus(task.isStatus());
                     try {
                         if(task.getCompletedAt() != null)
                            taskDialog.setComplitedAt(stringToCalendar(task.getCompletedAt(), p));
                     } catch (ParseException e) {
                         throw new RuntimeException(e);
                     }
                     taskDialog.setConfirmed(taskDialog.isConfirmed());

                 });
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
    public Calendar stringToCalendar(String dateStr, String pattern) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
        Date date = sdf.parse(dateStr); // Парсим строку в Date
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date); // Устанавливаем дату в Calendar
        return calendar;
    }
    private void showConfirmDialog(Task task, List<User> users) {
        ConfirmDialog confirmDialog = new ConfirmDialog(requireContext(), HomeFragment.this);
        confirmDialog.show();

        List<TextView> tvUser = new ArrayList<>();
        for(User user : users){
            TextView tv = new TextView(requireContext());
            tv.setText(user.getSurname() + " " +
                    user.getFirstName() + " " +
                    (user.getLastName() != null ? user.getLastName() : ""));
            tv.setTextColor(Color.BLACK);
            tvUser.add(tv);
        }

        confirmDialog.setUsers(tvUser);
        confirmDialog.setTaskId(task.getTaskId());
        confirmDialog.setTaskTitle(task.getTitle());
        confirmDialog.setTaskDescription(task.getDescription());
    }

    private String getTaskStatus(String startDateStr, String dueDateStr, boolean isCompleted) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Date startDate = null, dueDate = null, currentDate = new Date();

        try {
            if (startDateStr != null && !startDateStr.isEmpty()) {
                startDate = sdf.parse(startDateStr.split("T")[0]);
            }
            if (dueDateStr != null && !dueDateStr.isEmpty()) {
                dueDate = sdf.parse(dueDateStr.split("T")[0]);
            }
        } catch (ParseException e) {
            return "Ошибка даты";
        }

        if (isCompleted)
            return "Выполнена";

        if (dueDate != null && currentDate.after(dueDate))
            return "Просрочена";

        if (startDate != null && dueDate != null &&
                (currentDate.after(startDate) || currentDate.equals(startDate)) && currentDate.before(dueDate))
            return "В работе";

        if (startDate != null && currentDate.before(startDate))
            return "Запланирована";

        if(dueDate != null && dueDate.after(currentDate))
            return "В работе";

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
    private String formatCalendarDate(Calendar calendar) {
        if (calendar == null) return null;
        // Формат: yyyy.MM.dd
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        return sdf.format(calendar.getTime());
    }

    private String formatCalendarTime(Calendar calendar) {
        if (calendar == null) return null;
        // Формат: HH:mm
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        return sdf.format(calendar.getTime());
    }
    @Override
    public void onCreateTask(String taskTitle, String taskDescription, int taskType, boolean important, Calendar start, Calendar end, Calendar endTime, List<Task.TaskAssignments> assignments) {
        ApiService apiService = RetrofitClient.getApiService();
        String startDate = formatCalendarDate(start);
        String endDate = formatCalendarDate(end);
        String endTimeStr = formatCalendarTime(endTime);
        TaskRequest taskRequest = new TaskRequest(taskTitle, taskDescription, taskType, important, startDate, endDate, endTimeStr, assignments);
        Call<TaskResponse> call = apiService.createTask(taskRequest);
        call.enqueue(new Callback<TaskResponse>() {
            @Override
            public void onResponse(Call<TaskResponse> call, Response<TaskResponse> response) {
                if(response.isSuccessful()){

                    showInfo("Задача успешно добавлена");
                    loadCreatedByUserTasks();
                }
                else
                    showError("Ошибка запроса при создании задачи" + response.errorBody());
            }

            @Override
            public void onFailure(Call<TaskResponse> call, Throwable t) {
                showError(t.getMessage());
            }
        });
    }

    @Override
    public void onEditTask(int taskId, String taskTitle, String taskDescription, int taskType, boolean important, Calendar start, Calendar end, Calendar endTime, boolean status, Calendar completedAt, boolean isConfirmed, List<Task.TaskAssignments> assignments) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        SimpleDateFormat sdfTime = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());

        String endDate = (end != null) ? sdf.format(end.getTime()) : null;
        String endTimeStr = (endTime != null) ? sdfTime.format(endTime.getTime()) : null;
        String startDate = (start != null) ? sdf.format(start.getTime()) : null;
        String completedAtStr = (completedAt != null) ? sdf.format(completedAt.getTime()) : null;

        TaskRequest taskRequest = new TaskRequest(taskId, taskTitle, taskDescription,
                endDate, endTimeStr, startDate, important, taskType, status,
                completedAtStr, isConfirmed, assignments);
        ApiService apiService = RetrofitClient.getApiService();
        Call<TaskResponse> call = apiService.updateTask(taskRequest);
        call.enqueue(new Callback<TaskResponse>() {
            @Override
            public void onResponse(Call<TaskResponse> call, Response<TaskResponse> response) {
                if(response.isSuccessful()){

                    showInfo("Задача успешно обновлена");
                    loadCreatedByUserTasks();
                }
                else
                    showError("Ошибка обнавления задачи (метод)");
            }

            @Override
            public void onFailure(Call<TaskResponse> call, Throwable t) {

            }
        });
    }

    @Override
    public void onDeleteTask(int taskId) {
        ApiService apiService = RetrofitClient.getApiService();
        Call<Void> call = apiService.deleteTask(taskId);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if(response.isSuccessful()){
                    showInfo("Задача успешно удалена");
                    loadCreatedByUserTasks();
                }
                else{
                    showError("Ошибка удаления задачи (метод)");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showError("Ошибка удаления задачи (сеть)");
            }
        });
    }
    public void showInfo(String info){
        Snackbar.make(getView(), info, Snackbar.LENGTH_LONG).show();
    }

    @Override
    public void onConfirmApplied(int taskId) {
        ApiService apiService = RetrofitClient.getApiService();
        Call<String> call = apiService.confirmTask(taskId);
        call.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                String res = response.body();
                if(response.isSuccessful()){
                    showInfo("Задача выполнена");
                    loadCreatedByUserTasks();
                }
                else
                    showError("Ошибка при завершении задача (метод)");
            }

            @Override
            public void onFailure(Call<String> call, Throwable t) {
                showError("Ошибка при завершении задача (сеть)");
            }
        });
    }

    @Override
    public void onReturn(int taskId) {
        ApiService apiService = RetrofitClient.getApiService();
        Call<String> call = apiService.confirmedTask(taskId, false);
        call.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                String res = response.body();
                if(response.isSuccessful()) {
                    showInfo("Задача возвращена в работу");
                    loadCreatedByUserTasks();
                }
                else
                    showError("Ошибка при возврате задача (метод)");
            }

            @Override
            public void onFailure(Call<String> call, Throwable t) {
                showError("Ошибка при возврате задача (сеть)");
            }
        });
    }
}