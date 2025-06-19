package com.example.todoapp;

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

import androidx.annotation.NonNull;

import com.google.android.material.textfield.TextInputEditText;
import com.jaredrummler.materialspinner.MaterialSpinner;

public class StaffDialog extends Dialog {
    public interface StaffListener {
        void onOptionsApplied(
                String surname,
                String firstName,
                String thirdName,
                String role,
                String login,
                String password
        );
    }


    private final StaffListener listener;
    private TextInputEditText etSurname, etName, etThirdName, etLogin, etPassword; /////////asd
    private MaterialSpinner roleSpinner;
    private Button btnConfirm, btnCancel;

    public StaffDialog(@NonNull Context context, StaffListener listener) {
        super(context);
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_staff);

        etSurname = findViewById(R.id.SurnameField);
        etName = findViewById(R.id.FirstnameField);
        etThirdName = findViewById(R.id.ThirdnameField);
        etLogin = findViewById(R.id.LoginStaffField);
        etPassword = findViewById(R.id.PasswordStaffField);
        roleSpinner = findViewById(R.id.RoleSpinner);
        btnConfirm = findViewById(R.id.btn_save_staff);
        btnCancel = findViewById(R.id.btn_cancel_staff);

        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
        }

        // Инициализация Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                getContext(),
                R.array.role_array, // тестовый массив
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);

        // Кнопка сброса
        btnCancel.setOnClickListener(v -> {
            dismiss();
        });

        // Кнопка применения
        btnConfirm.setOnClickListener(v -> {
            if (etSurname.getText().toString().isEmpty() ||
                    etName.getText().toString().isEmpty() ||
                    etLogin.getText().toString().isEmpty() ||
                    etPassword.getText().toString().isEmpty() ) {
                if (etSurname.getText().toString().isEmpty())
                    etSurname.setError("Обязательное поле!");
                if (etName.getText().toString().isEmpty())
                    etName.setError("Обязательное поле!");
                if (etLogin.getText().toString().isEmpty())
                    etLogin.setError("Обязательное поле!");
                if (etPassword.getText().toString().isEmpty())
                    etPassword.setError("Обязательное поле!");
                return;

            }

            if (listener != null) {
                listener.onOptionsApplied(
                        etSurname.getText().toString(),
                        etName.getText().toString(),
                        etThirdName.getText().toString(),
                        String.valueOf(roleSpinner.getText()),
                        etLogin.getText().toString(),
                        etPassword.getText().toString()
                );
            }
            dismiss();
        });
    }
}

