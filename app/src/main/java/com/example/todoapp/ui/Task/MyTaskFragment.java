package com.example.todoapp.ui.Task;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.todoapp.R;
import com.google.android.material.bottomsheet.BottomSheetDialog;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link MyTaskFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class MyTaskFragment extends Fragment {


    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private LinearLayout cardsContainer;

    public MyTaskFragment() {
        // Required empty public constructor
    }

    public static MyTaskFragment newInstance(String param1, String param2) {
        MyTaskFragment fragment = new MyTaskFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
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

        // Добавляем карточки
        addCards();
        return view;
    }
    private void addCards() {
        // Создаём и добавляем карточки в контейнер
        for (int i = 0; i < 5; i++) {
            View cardView = LayoutInflater.from(getContext()).inflate(R.layout.card_layout, cardsContainer, false);

            // Находим элементы карточки (если нужно менять данные)
            TextView tvTitle = cardView.findViewById(R.id.tv_title);
            tvTitle.setText("Задача " + (i + 1));

            // Обработчик клика на карточку
            cardView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String taskTitle = ((TextView) v.findViewById(R.id.tv_title)).getText().toString();
                    showBottomSheet(taskTitle, cardView);
                }
            });

            cardsContainer.addView(cardView);
        }
    }

    private void showBottomSheet(String title, View cardView) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext());
        View bottomSheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_layout, null);
        bottomSheetDialog.setContentView(bottomSheetView);

        // Настройка данных в Bottom Sheet (если нужно)
        TextView tvDescription = bottomSheetView.findViewById(R.id.tv_description);
        tvDescription.setText("Детали задачи: " + title);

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
}