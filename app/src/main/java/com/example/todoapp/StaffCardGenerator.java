package com.example.todoapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.widget.LinearLayout;

import androidx.cardview.widget.CardView;

public class StaffCardGenerator {
    public static CardView createCompetitorAnalysisCard(Context context, LinearLayout parentLayout) {
        // 1. Инфлейтим макет карточки
        CardView cardView = (CardView) LayoutInflater.from(context)
                .inflate(R.layout.staff_card, parentLayout, false);

        // 4. Добавляем карточку в родительский лэйаут
        parentLayout.addView(cardView);

        return cardView;
    }
}
