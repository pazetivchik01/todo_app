package com.example.todoapp.ui.home;

import static android.content.Context.MODE_PRIVATE;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.todoapp.ApiService;
import com.example.todoapp.Auth_activity;
import com.example.todoapp.ConfirmDialog;
import com.example.todoapp.FilterDialog;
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
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment implements TaskDialog.TaskListener, ConfirmDialog.ConfirmListener, FilterDialog.FilterListener {
    private LinearLayout cardsContainer;
    private FragmentHomeBinding binding;
    private Button btnAddTask, btnDeleteTask;

    private int filterSelectedStaffId = -1;
    private boolean filterImportant = false;
    private boolean filterCompleted = false;
    private boolean filterExpired = false;
    private boolean filterActive = false;
    private boolean filterPlanned = false;
    private String filterStartDate = "";
    private String filterEndDate = "";
    private FilterDialog dialog;
    private boolean isFilterActive = false; // флаг активности фильтра

    public static boolean isEditTask = false;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        dialog = new FilterDialog(requireContext(), this);
        setHasOptionsMenu(true);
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
        SwipeRefreshLayout swipeRefreshLayout = binding.refreshCicrle2;
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                loadCreatedByUserTasks();
                swipeRefreshLayout.setRefreshing(false);
            }

        });
        return binding.getRoot();
    }
    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        menu.clear();
        inflater.inflate(R.menu.main, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }
    private void loadCreatedByUserTasks() {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (cardsContainer != null) {
                    cardsContainer.removeAllViews();
                }
                ApiService apiService = RetrofitClient.getApiService(getContext());
                Call<List<Task>> call = apiService.getCreatedByUserTasks();

                call.enqueue(new Callback<List<Task>>() {
                    @Override
                    public void onResponse(Call<List<Task>> call, Response<List<Task>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            showTasks(response.body());
                        } else {
                            showError(response.errorBody() != null ?
                                    response.errorBody().toString() : "Ошибка сервера");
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
    private void showTasks(List<Task> tasks) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {


        try {
            // Применяем фильтрацию
            List<Task> filteredTasks = filterTasks(tasks);

            // Сортируем задачи: "требует подтверждения" идут первыми
            sortTasksByPriority(filteredTasks);

            // Очищаем контейнер и создаём список карточек
            cardsContainer.removeAllViews();
            List<View> taskCards = new ArrayList<>();

            LayoutInflater inflater = LayoutInflater.from(getContext());

            // Создаём карточки для отфильтрованных задач
            for (int i = 0; i < filteredTasks.size(); i++) {
                Task task = filteredTasks.get(i);
                View taskView = createTaskCard(inflater, task);
                taskCards.add(taskView);

                // Добавляем разделитель (кроме последнего элемента)
                if (i < filteredTasks.size() - 1) {
                    View divider = createDivider();
                    taskCards.add(divider);
                }
            }

            // Показываем все карточки одним вызовом
            showCards(taskCards);

            // Обработка пустого списка
            if (filteredTasks.isEmpty()) {
                if (isFilterActive) {
                    showEmptyFilterState();
                } else {
                    showEmptyState();
                }
            }

        } catch (Exception exception) {
            showError(exception.getMessage());
        }
            }
        });
    }
    private void showEmptyFilterState() {
        TextView emptyView = new TextView(getContext());
        emptyView.setText("Нет задач, соответствующих выбранным фильтрам");
        emptyView.setGravity(Gravity.CENTER);
        emptyView.setTextColor(Color.GRAY);
        cardsContainer.addView(emptyView);
    }

    private void sortTasksByPriority(List<Task> tasks) {
        Collections.sort(tasks, (t1, t2) -> {
            boolean needsConfirmation1 = t1.isConfirmed() && !t1.isStatus();
            boolean needsConfirmation2 = t2.isConfirmed() && !t2.isStatus();
            return (needsConfirmation1 == needsConfirmation2) ? 0 : (needsConfirmation1 ? -1 : 1);
        });
    }
    private View createTaskCard(LayoutInflater inflater, Task task) {

                
            
        int taskId = task.getTaskId();
        View taskView = inflater.inflate(R.layout.card_layout, cardsContainer, false);
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {

        // Находим элементы UI
        TextView tvTitle = taskView.findViewById(R.id.tv_title);
        ImageView isImportant = taskView.findViewById(R.id.is_important);
        TextView tvStartDate = taskView.findViewById(R.id.tv_date_start);
        TextView tvEndDate = taskView.findViewById(R.id.tv_date_end);
        Button btnStatus = taskView.findViewById(R.id.statusBut);
        TextView countPerson = taskView.findViewById(R.id.count_person);

        // Заполняем основные поля
        populateBasicFields(task, tvTitle, isImportant, tvStartDate, tvEndDate, countPerson);

        // Настраиваем кнопку статуса
        setupStatusButton(task, btnStatus);

        // Настраиваем обработчик клика
        setupTaskClickListener(taskView, task, taskId);
            }
        });
        return taskView;
    }
    private void populateBasicFields(Task task, TextView tvTitle, ImageView isImportant,
                                     TextView tvStartDate, TextView tvEndDate, TextView countPerson) {
        tvTitle.setText(task.getTitle());
        isImportant.setVisibility(task.isImportant() ? View.VISIBLE : View.GONE);

        // Форматирование дат
        formatAndSetDates(task, tvStartDate, tvEndDate);

        // Количество участников
        countPerson.setText(String.valueOf(task.getAssignments().size()));
    }
    private void formatAndSetDates(Task task, TextView tvStartDate, TextView tvEndDate) {
        SimpleDateFormat sdfInput = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        SimpleDateFormat sdfOutput = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

        try {
            String startDateStr = task.getStartDate();
            String dueDateStr = task.getDueDate();

            // Дата начала
            Date date;
            if (startDateStr != null && !startDateStr.isEmpty()) {
                date = sdfInput.parse(startDateStr);
            } else {
                date = new Date(); // сегодняшняя дата
            }
            tvStartDate.setText(sdfOutput.format(date));

            // Дата окончания
            if (dueDateStr != null && !dueDateStr.isEmpty()) {
                date = sdfInput.parse(dueDateStr);
                tvEndDate.setText(sdfOutput.format(date));
            } else {
                tvEndDate.setText("ошибка");
            }
        } catch (ParseException exception) {
            showError("Ошибка преобразования даты " + exception.getMessage());
        }
    }
    private void setupStatusButton(Task task, Button btnStatus) {
        boolean isCompleted = task.isConfirmed();

        if (task.isConfirmed()) {
            if (task.isStatus()) {
                setupRegularStatusButton(task, btnStatus, isCompleted);
            } else {
                setupConfirmationButton(task, btnStatus);
            }
        } else {
            setupRegularStatusButton(task, btnStatus, false);
        }
    }
    private void setupConfirmationButton(Task task, Button btnStatus) {
        btnStatus.setText("Требует подтверждения");
        btnStatus.setBackgroundColor(Color.rgb(255, 255, 0));
        btnStatus.setEnabled(true);
        btnStatus.setTextColor(Color.BLACK);

        btnStatus.setOnClickListener(v -> {
            loadUsersAndShowConfirmDialog(task);
        });
    }
    private void setupRegularStatusButton(Task task, Button btnStatus, boolean isCompleted) {
        String status = getTaskStatus(task.getStartDate(), task.getDueDate(), isCompleted);

        if (status.equals("Выполнено")) {
            btnStatus.setBackgroundColor(Color.rgb(69, 216, 191));
        }

        btnStatus.setText(status);
    }
    private void loadUsersAndShowConfirmDialog(Task task) {
        List<User> users = new ArrayList<>();
        ApiService apiService = RetrofitClient.getApiService(getContext());

        int totalRequests = task.getAssignments().size();
        int[] completedRequests = {0};

        for (int i = 0; i < task.getAssignments().size(); i++) {
            List<Task.TaskAssignments> taskAssignments = task.getAssignments();
            Call<User> call = apiService.getUserById(taskAssignments.get(i).userId);

            call.enqueue(new Callback<User>() {
                @Override
                public void onResponse(Call<User> call, Response<User> response) {
                    if (response.isSuccessful()) {
                        users.add(response.body());
                    }

                    completedRequests[0]++;
                    if (completedRequests[0] == totalRequests) {
                        showConfirmDialog(task, users);
                    }
                }

                @Override
                public void onFailure(Call<User> call, Throwable t) {
                    completedRequests[0]++;
                    if (completedRequests[0] == totalRequests) {
                        showConfirmDialog(task, users);
                    }
                    showError("Ошибка при загрузке пользователей (сеть)");
                    logoutAndShowAuth();
                }
            });
        }
    }
    private void setupTaskClickListener(View taskView, Task task, int taskId) {
        taskView.setOnClickListener(v -> {
            if (task.isStatus() || (task.isConfirmed() && !task.isStatus())) {
                showInfo("Эту задачу редактировать нельзя");
                return;
            }

            openTaskEditDialog(task, taskId);
        });
    }
    private void openTaskEditDialog(Task task, int taskId) {
        TaskDialog taskDialog = new TaskDialog(requireContext(), this);
        taskDialog.show();
        isEditTask = true;
        taskDialog.setTaskId(taskId);
        taskDialog.setCardTitle("Редактирование задачи");
        taskDialog.setTaskTitle(task.getTitle());
        taskDialog.setTaskDescription(task.getDescription());
        taskDialog.taskType = task.getTypeId();
        taskDialog.btnDeleteTask.setVisibility(View.VISIBLE);
        taskDialog.btnConfirm.setText("Сохранить");
        taskDialog.setTaskAssignments(task.getAssignments());
        taskDialog.setIsImportant(task.isImportant());

        // Устанавливаем выбранных пользователей
        setSelectedUsers(taskDialog, task);

        // Устанавливаем даты
        setTaskDates(taskDialog, task);

        // Устанавливаем статусы
        taskDialog.setStatus(task.isStatus());
        setCompletedDate(taskDialog, task);
        taskDialog.setConfirmed(task.isConfirmed());
    }
    private void setSelectedUsers(TaskDialog taskDialog, Task task) {
        if (!task.getAssignments().isEmpty()) {
            List<Integer> usersId = new ArrayList<>();
            for (Task.TaskAssignments assignment : task.getAssignments()) {
                usersId.add(assignment.getUserId());
            }
            taskDialog.setSelectUser(usersId);
        }
    }

    private void setTaskDates(TaskDialog taskDialog, Task task) {
        try {
            if (task.getStartDate() != null) {
                String pattern = "yyyy-MM-dd'T'HH:mm:ss";
                taskDialog.dateStart = stringToCalendar(task.getStartDate(), pattern);
                taskDialog.setStartDate(stringToCalendar(task.getStartDate(), pattern));
            }

            String p = "yyyy-MM-dd'T'HH:mm:ss";
            taskDialog.dateEnd = stringToCalendar(task.getDueDate(), p);
            taskDialog.setEndDate(stringToCalendar(task.getDueDate(), p));

            if (task.getDueTime() != null) {
                String timePattern = task.getDueTime().length() > 5 ? "HH:mm:ss" : "HH:mm";
                taskDialog.timeEnd = stringToCalendar(task.getDueTime(), timePattern);
                taskDialog.setEndTime(stringToCalendar(task.getDueTime(), timePattern));
            }

        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    private void setCompletedDate(TaskDialog taskDialog, Task task) {
        try {
            if (task.getCompletedAt() != null) {
                String p = "yyyy-MM-dd'T'HH:mm:ss";
                taskDialog.setComplitedAt(stringToCalendar(task.getCompletedAt(), p));
            }
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    private View createDivider() {
        View divider = new View(getContext());
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1));
        divider.setBackgroundColor(Color.LTGRAY);
        return divider;
    }

    private void showEmptyState() {
        TextView emptyView = new TextView(getContext());
        emptyView.setText("Нет данных для отображения");
        emptyView.setGravity(Gravity.CENTER);
        cardsContainer.addView(emptyView);
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_filter) {
            ApiService apiService = RetrofitClient.getApiService(getContext());
            Call<List<User>> call = apiService.getAllUsers();

            call.enqueue(new Callback<List<User>>() {
                @Override
                public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                    List<User> users = response.body();
                    if(response.isSuccessful()){
                        dialog.setUsers(users);
                        dialog.show();

                    }
                }

                @Override
                public void onFailure(Call<List<User>> call, Throwable t) {

                    logoutAndShowAuth();
                }
            });
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showCards(List<View> taskCard){
        cardsContainer.removeAllViews();
        for (View taskV: taskCard) {
            if(taskV != null)
                cardsContainer.addView(taskV);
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
            return "Выполнено";
        if (dueDate != null && currentDate.after(dueDate))
            return "Просрочено";
        if (startDate != null && dueDate != null &&
                (currentDate.after(startDate) || currentDate.equals(startDate)) &&
                currentDate.before(dueDate) || currentDate.equals(dueDate))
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
    public void onCreateTask(String taskTitle, String taskDescription,
                             int taskType, boolean important,
                             Calendar start, Calendar end,
                             Calendar endTime, List<Task.TaskAssignments> assignments) {
        ApiService apiService = RetrofitClient.getApiService(getContext());
        String startDate = formatCalendarDate(start);
        String endDate = formatCalendarDate(end);
        String endTimeStr = formatCalendarTime(endTime);
        TaskRequest taskRequest = new TaskRequest(taskTitle, taskDescription,
                taskType, important,
                startDate, endDate,
                endTimeStr, assignments);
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
                logoutAndShowAuth();
            }
        });
    }

    @Override
    public void onEditTask(int taskId, String taskTitle,
                           String taskDescription, int taskType,
                           boolean important, Calendar start,
                           Calendar end, Calendar endTime,
                           boolean status, Calendar completedAt,
                           boolean isConfirmed, List<Task.TaskAssignments> assignments) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        SimpleDateFormat sdfTime = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
        String endDate = (end != null) ? sdf.format(end.getTime()) : null;
        String endTimeStr = (endTime != null) ? sdfTime.format(endTime.getTime()) : null;
        String startDate = (start != null) ? sdf.format(start.getTime()) : null;
        String completedAtStr = (completedAt != null) ? sdf.format(completedAt.getTime()) : null;
        TaskRequest taskRequest = new TaskRequest(taskId, taskTitle, taskDescription,
                endDate, endTimeStr, startDate, important, taskType, status,
                completedAtStr, isConfirmed, assignments);
        ApiService apiService = RetrofitClient.getApiService(getContext());
        Call<TaskResponse> call = apiService.updateTask(taskRequest);
        call.enqueue(new Callback<TaskResponse>() {
            @Override
            public void onResponse(Call<TaskResponse> call, Response<TaskResponse> response) {
                if(response.isSuccessful()){
                    showInfo("Задача успешно обновлена");
                    loadCreatedByUserTasks();
                }
                else
                    showError("Ошибка обнавления задачи (метод)" + response.body());
            }
            @Override
            public void onFailure(Call<TaskResponse> call, Throwable t) {
                logoutAndShowAuth();
            }
        });
    }

    @Override
    public void onDeleteTask(int taskId) {
        ApiService apiService = RetrofitClient.getApiService(getContext());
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
                logoutAndShowAuth();
            }
        });
    }
    public void showInfo(String info){
        Snackbar.make(getView(), info, Snackbar.LENGTH_LONG).show();
    }

    @Override
    public void onConfirmApplied(int taskId) {
        ApiService apiService = RetrofitClient.getApiService(getContext());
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
                logoutAndShowAuth();
            }
        });
    }

    @Override
    public void onReturn(int taskId) {
        ApiService apiService = RetrofitClient.getApiService(getContext());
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
                logoutAndShowAuth();
            }
        });
    }
    private List<Task> filterTasks(List<Task> allTasks) {
        if (!isFilterActive) {
            return allTasks; // Если фильтр не активен, возвращаем все задачи
        }

        List<Task> filteredTasks = new ArrayList<>();

        for (Task task : allTasks) {
            if (shouldShowTask(task)) {
                filteredTasks.add(task);
            }
        }

        return filteredTasks;
    }

    private boolean shouldShowTask(Task task) {
        // Проверяем фильтр по важности
        if (filterImportant && !task.isImportant()) {
            return false;
        }

        // Проверяем фильтр по статусу выполнения
        if (filterCompleted && !task.isConfirmed()) {
            return false;
        }

        // Проверяем фильтр по статусу задачи
        String taskStatus = getTaskStatus(task.getStartDate(), task.getDueDate(), task.isConfirmed());

        if (filterExpired && !taskStatus.equals("Просрочена")) {
            return false;
        }

        if (filterActive && !taskStatus.equals("В работе")) {
            return false;
        }

        if (filterPlanned && !taskStatus.equals("Запланирована")) {
            return false;
        }

        // ИСПРАВЛЕННАЯ проверка фильтра по сотруднику
        if (filterSelectedStaffId != -1) { // -1 означает "Все"
            boolean hasStaff = false;
            for (Task.TaskAssignments assignment : task.getAssignments()) {
                if (assignment.getUserId() == filterSelectedStaffId) {
                    hasStaff = true;
                    break;
                }
            }
            if (!hasStaff) {
                return false;
            }
        }

        // Проверяем фильтр по датам
        if (!filterStartDate.isEmpty() || !filterEndDate.isEmpty()) {
            if (!isTaskInDateRange(task)) {
                return false;
            }
        }

        return true;
    }

    private boolean isTaskInDateRange(Task task) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            Date taskStartDate = null;
            Date taskEndDate = null;

            if (task.getStartDate() != null && !task.getStartDate().isEmpty()) {
                taskStartDate = sdf.parse(task.getStartDate().split("T")[0]);
            }
            if (task.getDueDate() != null && !task.getDueDate().isEmpty()) {
                taskEndDate = sdf.parse(task.getDueDate().split("T")[0]);
            }

            Date filterStart = null;
            Date filterEnd = null;

            if (!filterStartDate.isEmpty()) {
                filterStart = sdf.parse(filterStartDate);
            }
            if (!filterEndDate.isEmpty()) {
                filterEnd = sdf.parse(filterEndDate);
            }

            // Проверяем пересечение диапазонов дат
            if (filterStart != null && taskEndDate != null && taskEndDate.before(filterStart)) {
                return false;
            }
            if (filterEnd != null && taskStartDate != null && taskStartDate.after(filterEnd)) {
                return false;
            }

            return true;

        } catch (ParseException e) {
            return true; // В случае ошибки показываем задачу
        }
    }

    @Override
    public void onFiltersApplied(
            boolean important,
            boolean completed,
            boolean expired,
            boolean active,
            boolean planned,
            int selectedStaffId,
            String startDate,
            String endDate
    ) {
        // Сохраняем параметры фильтра
        filterImportant = important;
        filterCompleted = completed;
        filterExpired = expired;
        filterActive = active;
        filterPlanned = planned;
        filterSelectedStaffId = selectedStaffId; // Сохраняем ID
        filterStartDate = startDate != null ? startDate : "";
        filterEndDate = endDate != null ? endDate : "";
        isFilterActive = true;

        // Применяем фильтры
        StringBuilder filters = new StringBuilder("Применены фильтры:\n");
        if (important) filters.append("• Важные\n");
        if (completed) filters.append("• Выполненные\n");
        if (expired) filters.append("• Просроченные\n");
        if (active) filters.append("• В работе\n");
        if (planned) filters.append("• Запланированные\n");
        if (selectedStaffId != -1) {
            filters.append("• По сотруднику\n");
        }
        if (!startDate.isEmpty() || !endDate.isEmpty()) {
            filters.append("Период: ").append(startDate).append(" - ").append(endDate);
        }

        showInfo("Фильтры применены");

        // Перезагружаем задачи с применением фильтров
        loadCreatedByUserTasks();
    }

    @Override
    public void onFiltersCleared() {
        // Сбрасываем все фильтры
        filterImportant = false;
        filterCompleted = false;
        filterExpired = false;
        filterActive = false;
        filterPlanned = false;
        filterSelectedStaffId = -1; // Сбрасываем ID
        filterStartDate = "";
        filterEndDate = "";
        isFilterActive = false;

        showInfo("Фильтры сброшены");

        // Перезагружаем все задачи
        loadCreatedByUserTasks();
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