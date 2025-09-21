package com.example.todoapp;

import static android.content.Context.MODE_PRIVATE;
import static com.example.todoapp.ui.StaffFragment.StaffFragment.isEditStaff;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.jaredrummler.materialspinner.MaterialSpinner;

public class StaffDialog extends Dialog {

    public int getUserid() {
        return userid;
    }

    public void setUserid(int userid) {
        this.userid = userid;
    }

    public interface StaffListener {

        void onOptionsApplied(String surname, String firstName, String thirdName, String role, String login, String password, int userId);
        void onSoftDelete(int userid);
    }


    private final StaffListener listener;
    private TextView title;
    private TextInputEditText etSurname, etName, etThirdName, etLogin;
    public TextInputEditText etPassword;
    public TextInputLayout etPass;
    public MaterialSpinner roleSpinner;
    private Button btnConfirm, btnCancel;
    public Button btnDelete;
    private int userid;

    public StaffDialog(@NonNull Context context, StaffListener listener) {
        super(context);
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_staff);

        btnDelete = findViewById(R.id.btn_delete_staff);
        etPass = findViewById(R.id.etPassword);
        title = findViewById(R.id.title);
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
        SharedPreferences sp = getContext().getSharedPreferences("auth", MODE_PRIVATE);
        if (sp.getString("user_role", "worker").equals("admin")){
            ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                    getContext(),
                    R.array.role_array_admin, // тестовый массив
                    android.R.layout.simple_spinner_item
            );
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            roleSpinner.setAdapter(adapter);
        }
        else{
            ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                    getContext(),
                    R.array.role_array_manager, // тестовый массив
                    android.R.layout.simple_spinner_item
            );
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            roleSpinner.setAdapter(adapter);
        }

        // Кнопка сброса
        btnCancel.setOnClickListener(v -> {
            dismiss();
        });
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null) {
                    listener.onSoftDelete(userid);
                    dismiss();
                }
            }
        });
        // Кнопка применения
        btnConfirm.setOnClickListener(v -> {
            if (etSurname.getText().toString().isEmpty() ||
                    etName.getText().toString().isEmpty() ||
                    etLogin.getText().toString().isEmpty() ||
                    (etPassword.getText().toString().isEmpty() && !isEditStaff) ) {
                if (etSurname.getText().toString().isEmpty())
                    etSurname.setError("Обязательное поле!");
                if (etName.getText().toString().isEmpty())
                    etName.setError("Обязательное поле!");
                if (etLogin.getText().toString().isEmpty())
                    etLogin.setError("Обязательное поле!");
                if (etPassword.getText().toString().isEmpty() && !isEditStaff)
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
                        etPassword.getText().toString(), userid
                );
            }
            dismiss();
        });
    }
    public void setTitleText(String text) {
        if (title != null) {
            title.setText(text);
        }
    }

    public void setEtSurname(String text) {
        if (etSurname != null) {
            etSurname.setText(text);
        }
    }
    public void setEtName(String text) {
        if (etName != null) {
            etName.setText(text);
        }
    }
    public void setEtThirdName(String text) {
        if (etThirdName != null) {
            etThirdName.setText(text);
        }
    }
    public void setEtLogin(String text) {
        if (etLogin != null) {
            etLogin.setText(text);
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
}

