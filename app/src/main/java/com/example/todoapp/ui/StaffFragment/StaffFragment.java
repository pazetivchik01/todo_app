package com.example.todoapp.ui.StaffFragment;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import com.example.todoapp.CardGenerator;
import com.example.todoapp.MainActivity;
import com.example.todoapp.R;
import com.example.todoapp.ui.StaffCardGenerator;


public class StaffFragment extends Fragment {



    public StaffFragment() {
    }

    public static StaffFragment newInstance() {
        return new StaffFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_staff, container, false);
        LinearLayout cardsContainer = view.findViewById(R.id.staff_cards_container);
        for(int i = 0; i<10; i++)
        {
        StaffCardGenerator.createCompetitorAnalysisCard(getContext(), cardsContainer);
        }
        return view;
    }
}