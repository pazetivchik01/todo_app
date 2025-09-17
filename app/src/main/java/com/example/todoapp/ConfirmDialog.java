package com.example.todoapp;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.jaredrummler.materialspinner.MaterialSpinner;

import org.w3c.dom.Text;

import java.util.Calendar;
import java.util.List;

public class ConfirmDialog extends Dialog {

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }



    public interface ConfirmListener {
        void onConfirmApplied(int taskId);
        void onReturn(int taskId);
    }

    private final ConfirmDialog.ConfirmListener listener;
    private Button btnCancel, btnReturn, btnConfirm;
    private TextView tvTitleTask, tvTaskDescription;
    private LinearLayout userList;
    private int taskId = 0;


    public void setTaskTitle(String title){
        if(title != null)
            tvTitleTask.setText(title);
    }
    public void setTaskDescription(String description){
        if(description != null)
            tvTaskDescription.setText(description);
    }
    public void setUsers(List<TextView> tv){
        for(int i = 0; i < tv.size(); i++){
            userList.addView(tv.get(i));
        }
    }

    public ConfirmDialog(@NonNull Context context, ConfirmDialog.ConfirmListener listener) {
        super(context);
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.confirm_task_layout);

        // Инициализация элементов
        tvTitleTask = findViewById(R.id.title);
        tvTaskDescription = findViewById(R.id.description);
        btnCancel = findViewById(R.id.btn_cancel_task);
        btnReturn = findViewById(R.id.btn_return_task);
        btnConfirm = findViewById(R.id.btn_confirm_task);
        userList = findViewById(R.id.staff_list_container);

        // Настройка окна
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
        }

        // Кнопка отмены
        btnCancel.setOnClickListener(v -> dismiss());

        // Кнопка возврата
        btnReturn.setOnClickListener(v -> {
            if(listener != null){
                listener.onReturn(taskId);
            }
            dismiss();
        });

        // Кнопка подтверждения
        btnConfirm.setOnClickListener(v -> {
            if (listener != null) {
                listener.onConfirmApplied(taskId);
            }
            dismiss();
        });
    }



}
