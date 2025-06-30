package com.example.todoapp;

import static androidx.core.content.ContentProviderCompat.requireContext;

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

import com.example.todoapp.Models.TaskType;
import com.example.todoapp.Models.User;
import com.example.todoapp.ui.StaffFragment.StaffFragment;
import com.google.android.material.textfield.TextInputEditText;
import com.jaredrummler.materialspinner.MaterialSpinner;

import java.util.Calendar;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TaskDialog extends Dialog {

    public interface TaskListener {

        void onOptionsApplied(String taskTitle, String taskDescription, int taskType, boolean important, List<Integer> usersId, Calendar start, Calendar end, Calendar endTime);
        void onDeleteTask(int userid);
    }


    private final TaskListener listener;
    private TextView title, beforeTaskType, beforeUser;
    private TextInputEditText etTaskTitle, etTaskDescription;
    public TextInputEditText etPassword;
    public MaterialSpinner TaskTypeSpinner;
    private Button btnConfirm, btnCancel, btnDateStart, btnDateEnd, btnTimeEnd;
    public Button btnDelete;
    public Calendar dateStart, dateEnd;
    public Calendar timeEnd;

    private CheckBox isImportant;
    private List<Integer> idTaskType, idUser;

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
        beforeUser = findViewById(R.id.beforeUser);
        etTaskTitle = findViewById(R.id.TaskTittleField);
        etTaskDescription = findViewById(R.id.TaskDescriptionField);
        TaskTypeSpinner = findViewById(R.id.TypeOfTaskSpinner);
        isImportant = findViewById(R.id.is_important);
        btnDateStart = findViewById(R.id.datePickerStart);
        btnDateEnd = findViewById(R.id.datePickerEnd);
        btnTimeEnd = findViewById(R.id.timePickerEnd);
        btnDelete = findViewById(R.id.btn_delete_task);
        btnConfirm = findViewById(R.id.btn_save_task);
        btnCancel = findViewById(R.id.btn_cancel_task);

        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
        }

        ArrayAdapter<CharSequence> adapterTask = ArrayAdapter.createFromResource(
                getContext(),
                R.array.role_array,
                android.R.layout.simple_spinner_item
        );

        initTaskOfTypeSpinner(adapterTask);

        adapterTask.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        TaskTypeSpinner.setAdapter(adapterTask);

        btnDateStart.setOnClickListener(v -> dateStart = showDatePickerDialog(btnDateStart));
        btnDateEnd.setOnClickListener(v -> dateEnd = showDatePickerDialog(btnDateEnd));
        btnTimeEnd.setOnClickListener(v -> timeEnd = showTimePickerDialog(btnTimeEnd));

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
                    TaskTypeSpinner.getSelectedIndex() == -1 ||
                    dateEnd == null) ||
                    ((dateEnd != null && dateStart != null) && dateEnd.after(dateStart))) {
                    if(etTaskTitle.getText().toString().isEmpty())
                        etTaskTitle.setError("Обязательное поле!");
                    if(etTaskDescription.getText().toString().isEmpty())
                        etTaskDescription.setError("Обязательное поле!");
                    if(TaskTypeSpinner.getSelectedIndex() == -1)
                        beforeTaskType.setTextColor(Color.rgb(255,0,0));
                    if((dateEnd != null && dateStart != null) && dateEnd.before(dateStart))
                        showError("Дата сдачи раньше чем дата начала!");
                return;

            }
            // Создаём слушатель для UserDialog
            UserDialog.UserListener userListener = new UserDialog.UserListener() {
                @Override
                public void onUsersApplied(List<Integer> usersId) {

                    idUser = usersId;
                }

                @Override
                public void onUsersClear() {
                    Toast.makeText(getContext(), "Пользователи не выбраны", Toast.LENGTH_SHORT).show();
                }
            };

            UserDialog dialog = new UserDialog(getContext(), userListener);
            dialog.show();


            if (listener != null) {
                listener.onOptionsApplied(
                        etTaskTitle.getText().toString(),
                        etTaskDescription.getText().toString(),
                        idTaskType.get(TaskTypeSpinner.getSelectedIndex()),
                        isImportant.isChecked(),
                        idUser,
                        dateStart,
                        dateEnd,
                        timeEnd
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

    public void setTitleText(String text) {
        if (title != null) {
            title.setText(text);
        }
    }
    public void setEtPassword(String text) {
        if (etPassword != null) {
            etPassword.setText(text);
        }
    }

    public void setConfirmButtonText(String text) {
        if (btnConfirm != null) {
            btnConfirm.setText(text);
        }
    }
    private void showError(String message) {
        Log.d("FUNC", message);
        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
    }
}
