package com.example.todoapp.ui.Task;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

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
import com.example.todoapp.Models.Task;
import com.example.todoapp.R;
import com.example.todoapp.RetrofitClient;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class MyTaskFragment extends Fragment {



    private LinearLayout cardsContainer;

    public MyTaskFragment() {
        // Required empty public constructor
    }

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
        View view = inflater.inflate(R.layout.fragment_personal_task, container, false);
        cardsContainer = view.findViewById(R.id.cards_container);
        loadMyTasks();


        return view;
    }

    private void loadMyTasks() {
        if(cardsContainer != null){
            cardsContainer.removeAllViews();
        }
        ApiService apiService = RetrofitClient.getApiService();
        Call<List<Task>> call = apiService.getAssignedTasks();

        call.enqueue(new Callback<List<Task>>() {
            @Override
            public void onResponse(Call<List<Task>> call, Response<List<Task>> response) {


                if (response.isSuccessful() && response.body() != null) {
                    showTasks(response.body());
                } else {
                    showError(response.errorBody().toString());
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


                btnStatus.setText("В работе");
                countPerson.setText(String.valueOf(task.getAssignments().size()));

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

                        showBottomSheet(tvTitle.getText().toString(), task.getDescription(), task.isImportant(),
                                tvStartDate.getText().toString(),
                                tvEndDate.getText().toString(), task.getAssignments().size(),
                                cardsContainer);
                    }
                });
                cardsContainer.addView(taskView);
            }

            if (tasks.isEmpty()) {
                TextView emptyView = new TextView(getContext());
                emptyView.setText("Нет данных для отображения");
                emptyView.setGravity(Gravity.CENTER);
                cardsContainer.addView(emptyView);
            }
        }
        catch (Exception exception){
            showError(exception.getMessage());
        }

    }
    private void showBottomSheet(String title, String description, boolean isImportnant,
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
                                Toast.makeText(getContext(), "Задача сдана на проверку", Toast.LENGTH_LONG).show();
                                cardsContainer.removeView(cardView);
                                bottomSheetDialog.dismiss();
                            }
                        })
                        .setNegativeButton("Нет", null);
                builder.show();
            }
        });

        bottomSheetDialog.show();
    }
    private void showError(String message) {
        Log.d("FUNC", message);
        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
    }
}