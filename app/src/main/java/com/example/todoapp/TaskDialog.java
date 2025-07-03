package com.example.todoapp;

import static com.example.todoapp.ui.home.HomeFragment.isEditTask;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.todoapp.Models.Task;
import com.example.todoapp.Models.TaskType;
import com.google.android.material.textfield.TextInputEditText;
import com.jaredrummler.materialspinner.MaterialSpinner;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TaskDialog extends Dialog implements UserDialog.UserListener {

    public interface TaskListener {

        void onCreateTask(String taskTitle,
                          String taskDescription,
                          int taskType,
                          boolean important,
                          Calendar start,
                          Calendar end,
                          Calendar endTime,
                          List<Task.TaskAssignments> assignments);
        void onEditTask(int taskId,
                        String taskTitle,
                        String taskDescription,
                        int taskType,
                        boolean important,
                        Calendar start,
                        Calendar end,
                        Calendar endTime,
                        boolean status,
                        Calendar completedAt,
                        boolean isConfirmed,

                        List<Task.TaskAssignments> assignments);
        void onDeleteTask(int taskId);
    }


    private final TaskListener listener;
    private TextView title, beforeTaskType;
    private TextInputEditText etTaskTitle, etTaskDescription;
    public MaterialSpinner taskTypeSpinner;
    private Button btnConfirm, btnCancel, btnDateStart, btnDateEnd, btnTimeEnd, btnUserPicker;
    public Button btnDelete;
    public Calendar dateStart, dateEnd;
    public Calendar timeEnd;
    public int taskType = 0;
    public UserDialog userDialog = new UserDialog(getContext(), TaskDialog.this);
    private CheckBox isImportant;
    private List<Integer> idTaskType = new ArrayList<>();
    private List<Integer> idUser = new ArrayList<>();
    private List<Task.TaskAssignments> taskAssignments = new ArrayList<>();
/////////////////////////////////

    public void setStartDate(Calendar s) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        String date = sdf.format(s.getTime());
        btnDateStart.setText(date);
    }
    public void setEndDate(Calendar e){
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        String date = sdf.format(e.getTime());
        btnDateEnd.setText(date);
    }


    public void setIsImportant(boolean state){
        isImportant.setChecked(state);
    }

    public void setSelectUser(List<Integer> usersId){
        userDialog.selectedUser = usersId;
    }

    public void setTaskType(int taskType){
        for (int i = 0; i < idTaskType.size(); i++){
            if(taskType == idTaskType.get(i)){
                taskTypeSpinner.setSelectedIndex(i);
            }
        }
    }
    public void setCardTitle(String title){
        this.title.setText(title);
    }
    public void setTaskDescription(String description){
        etTaskDescription.setText(description);
    }
    public void setTaskTitle(String title){
        etTaskTitle.setText(title);
    }

/////////////////
    public TaskDialog(@NonNull Context context, TaskListener listener) {
        super(context);
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_new_task_layout);
        title = findViewById(R.id.title);
        beforeTaskType = findViewById(R.id.beforeTaskType);
        etTaskTitle = findViewById(R.id.TaskTittleField);
        etTaskDescription = findViewById(R.id.TaskDescriptionField);
        taskTypeSpinner = findViewById(R.id.TypeOfTaskSpinner);
        isImportant = findViewById(R.id.is_important);
        btnUserPicker = findViewById(R.id.userPickerButton);
        btnDateStart = findViewById(R.id.datePickerStart);
        btnDateEnd = findViewById(R.id.datePickerEnd);
        btnTimeEnd = findViewById(R.id.timePickerEnd);
        btnDelete = findViewById(R.id.btn_delete_task);
        btnConfirm = findViewById(R.id.btn_save_task);
        btnCancel = findViewById(R.id.btn_cancel_task);

        ArrayAdapter<CharSequence> adapterTask = new ArrayAdapter<>(getContext(), R.layout.add_new_task_layout, new ArrayList<>());
        initTaskOfTypeSpinner(adapterTask);
        adapterTask.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        taskTypeSpinner.setAdapter(adapterTask);

        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
        }



        btnDateStart.setOnClickListener(v -> dateStart = showDatePickerDialog(btnDateStart));
        btnDateEnd.setOnClickListener(v -> dateEnd = showDatePickerDialog(btnDateEnd));
        btnTimeEnd.setOnClickListener(v -> timeEnd = showTimePickerDialog(btnTimeEnd));
        btnUserPicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                userDialog.show();
            }
        });

        // Кнопка сброса
        btnCancel.setOnClickListener(v -> {
            dismiss();
        });
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null) {
//                    listener.onDeleteTask();//////////// -----------------------------_!!!!!!!!!!!!!!!!!! что в скобках
                    dismiss();
                }
            }
        });
        // Кнопка применения
        btnConfirm.setOnClickListener(v -> {

            if ((etTaskTitle.getText().toString().isEmpty() ||
                    etTaskDescription.getText().toString().isEmpty() ||
                    taskTypeSpinner.getSelectedIndex() == -1 ||
                    dateEnd == null) ||
                    ((dateEnd != null && dateStart != null) && dateEnd.after(dateStart))) {
                    if(etTaskTitle.getText().toString().isEmpty())
                        etTaskTitle.setError("Обязательное поле!");
                    if(etTaskDescription.getText().toString().isEmpty())
                        etTaskDescription.setError("Обязательное поле!");
                    if(taskTypeSpinner.getSelectedIndex() == -1)
                        beforeTaskType.setTextColor(Color.rgb(255,0,0));
                    if((dateEnd != null && dateStart != null) && dateEnd.before(dateStart))
                        showError("Дата сдачи раньше чем дата начала!");
                    if(dateEnd == null)
                        showError("Дата сдачи не выбранна");
                    return;

            }
            // Создаём слушатель для UserDialog




            for(int i = 0; i < idUser.size(); i++){
                Task.TaskAssignments taskAssignments1 = new Task.TaskAssignments();
                taskAssignments1.userId = idUser.get(i);
                taskAssignments1.toDelete = false;
                taskAssignments.add(taskAssignments1);
            }

            if (listener != null) {
                Log.e("test", String.valueOf(taskAssignments.size()));
                listener.onCreateTask(
                        etTaskTitle.getText().toString(),
                        etTaskDescription.getText().toString(),
                        idTaskType.get(taskTypeSpinner.getSelectedIndex()),
                        isImportant.isChecked(),
                        dateStart,
                        dateEnd,
                        timeEnd,
                        taskAssignments
                );
            }
            dismiss();
        });

    }
    private Calendar showDatePickerDialog(Button but) {
        Calendar calendar = Calendar.getInstance();
        Calendar dateReturn = Calendar.getInstance();;
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                getContext(),
                (view, year, month, dayOfMonth) -> {
                    dateReturn.set(Calendar.YEAR, year);
                    dateReturn.set(Calendar.MONTH, month);
                    dateReturn.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    String date = dayOfMonth + "." + (month + 1) + "." + year;
                    but.setText(date);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
        return dateReturn;
    }
    private Calendar showTimePickerDialog(Button but) {
        // Получаем текущее время для отображения в диалоге
        Calendar calendar = Calendar.getInstance();
        Calendar timeReturn = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        // Создаём TimePickerDialog
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                getContext(),
                (view, hourOfDay, minuteOfHour) -> {
                    // Устанавливаем выбранное время в объект Calendar
                    timeReturn.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    timeReturn.set(Calendar.MINUTE, minuteOfHour);

                    // Форматируем время для отображения на кнопке
                    String time = String.format("%02d:%02d", hourOfDay, minuteOfHour);
                    but.setText(time);
                },
                hour,
                minute,
                true // 24-часовой формат
        );
        timePickerDialog.show();
        return timeReturn;
    }


    private void initTaskOfTypeSpinner(ArrayAdapter<CharSequence> adapter) {
        try {
            ApiService apiService = RetrofitClient.getApiService();
            Call<List<TaskType>> call = apiService.getTaskTypes();

            call.enqueue(new Callback<List<TaskType>>() {
                @Override
                public void onResponse(Call<List<TaskType>> call, Response<List<TaskType>> response) {


                    if (response.isSuccessful() && response.body() != null) {
                        List<TaskType> taskTypes = response.body();
                        adapter.clear();
                        for (TaskType taskType : taskTypes){
                            adapter.add(taskType.getTypeName());
                            idTaskType.add(taskType.getTypeId());
                        }
                        if(!isEditTask)
                            taskTypeSpinner.setSelectedIndex(0);
                        else
                            setTaskType(taskType);
                    } else {
                        showError("Ошибка при получении типов задач (метод)");
                        dismiss();
                    }
                }

                @Override
                public void onFailure(Call<List<TaskType>> call, Throwable t) {
                    showError("Сетевая ошибка: " + t.getMessage());
                    dismiss();
                }
            });
        }
        catch (Exception exception){
            showError("Ошибка при получении типов задач (запрос)");
            dismiss();
        }
    }
    @Override
    public void onUsersApplied(List<Integer> usersId) {
        idUser = usersId;
        showError(idUser.toString() + "asdsada");
    }

    @Override
    public void onUsersClear() {
        idUser.clear();
    }
    private void showError(String message) {
        Log.d("FUNC", message);
        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
    }


}
