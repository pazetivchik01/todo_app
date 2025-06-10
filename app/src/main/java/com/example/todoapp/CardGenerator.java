package com.example.todoapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;

public class CardGenerator {

    public static CardView createCompetitorAnalysisCard(Context context, LinearLayout parentLayout) {
        // 1. Инфлейтим макет карточки
        CardView cardView = (CardView) LayoutInflater.from(context)
                .inflate(R.layout.card_layout, parentLayout, false);

        // 2. Находим элементы
        TextView tvTitle = cardView.findViewById(R.id.tv_title);
        TextView tvDateStart = cardView.findViewById(R.id.tv_date_start);
        TextView tvDateEnd = cardView.findViewById(R.id.tv_date_end);
        TextView tvCountPerson = cardView.findViewById(R.id.count_person);
        TextView statusBut = cardView.findViewById(R.id.statusBut);
        TextView statusBut2 = cardView.findViewById(R.id.statusBut2);

        // 3. Устанавливаем данные
        tvTitle.setText("Анализ конкурентов");
        tvDateStart.setText("09.06.2025");
        tvDateEnd.setText("09.06.2025");
        tvCountPerson.setText("1");
        statusBut2.setText("В работе");

        // 4. Добавляем карточку в родительский лэйаут
        parentLayout.addView(cardView);

        return cardView;
    }
}