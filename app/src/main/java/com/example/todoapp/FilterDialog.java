package com.example.todoapp;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.Spinner;

import androidx.annotation.NonNull;

import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.jaredrummler.materialspinner.MaterialSpinner;

import java.util.Calendar;

public class FilterDialog extends Dialog {
    public interface FilterListener {
        void onFiltersApplied(
                boolean important,
                boolean completed,
                boolean expired,
                boolean active,
                boolean planned,
                String selectedStaff,
                String startDate,
                String endDate
        );
        void onFiltersCleared();
    }

    private final FilterListener listener;
    private CheckBox cbImportant, cbCompleted, cbExpired, cbActive, cbPlanned;
    private MaterialSpinner staffSpinner;
    private Button btnStartDate, btnEndDate;

    public FilterDialog(@NonNull Context context, FilterListener listener) {
        super(context);
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_filter);

        // Инициализация элементов
        cbImportant = findViewById(R.id.filter_important);
        cbCompleted = findViewById(R.id.filter_completed);
        cbExpired = findViewById(R.id.filter_expired);
        cbActive = findViewById(R.id.filter_active);
        cbPlanned = findViewById(R.id.filter_planned);
        staffSpinner = findViewById(R.id.staffSpinner);
        btnStartDate = findViewById(R.id.startDate);
        btnEndDate = findViewById(R.id.endDate);
        Button btnClear = findViewById(R.id.btn_clear);
        Button btnApply = findViewById(R.id.btn_apply);

        // Настройка окна
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
        }

        // Инициализация Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                getContext(),
                R.array.staff_array, // тестовый массив
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        staffSpinner.setAdapter(adapter);

        // Обработчики кнопок дат
        btnStartDate.setOnClickListener(v -> showDatePickerDialog(true));
        btnEndDate.setOnClickListener(v -> showDatePickerDialog(false));

        // Кнопка сброса
        btnClear.setOnClickListener(v -> {
            resetAllFilters();
            if (listener != null) {
                listener.onFiltersCleared();
            }
        });

        // Кнопка применения
        btnApply.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFiltersApplied(
                        cbImportant.isChecked(),
                        cbCompleted.isChecked(),
                        cbExpired.isChecked(),
                        cbActive.isChecked(),
                        cbPlanned.isChecked(),
                        String.valueOf(staffSpinner.getText()),
                        btnStartDate.getText().toString(),
                        btnEndDate.getText().toString()
                );
            }
            dismiss();
        });
    }

    private void showDatePickerDialog(boolean isStartDate) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                getContext(),
                (view, year, month, dayOfMonth) -> {
                    String date = dayOfMonth + "." + (month + 1) + "." + year;
                    if (isStartDate) {
                        btnStartDate.setText(date);
                    } else {
                        btnEndDate.setText(date);
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void resetAllFilters() {
        cbImportant.setChecked(false);
        cbCompleted.setChecked(false);
        cbExpired.setChecked(false);
        cbActive.setChecked(false);
        cbPlanned.setChecked(false);
        staffSpinner.setSelectedIndex(0);
        btnStartDate.setText("дата начала");
        btnEndDate.setText("дата конца");
    }
}