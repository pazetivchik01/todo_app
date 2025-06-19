package com.example.todoapp.ui.StaffFragment;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.example.todoapp.ApiService;
import com.example.todoapp.Auth_activity;
import com.example.todoapp.Models.CreateStaffRequest;
import com.example.todoapp.Models.CreateStaffResponse;
import com.example.todoapp.R;
import com.example.todoapp.RetrofitClient;
import com.example.todoapp.StaffDialog;
import com.example.todoapp.ui.StaffCardGenerator;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class StaffFragment extends Fragment implements StaffDialog.StaffListener {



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
        Button btnAddStaff = view.findViewById(R.id.add_staff);
        btnAddStaff.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                StaffDialog dialog = new StaffDialog(requireContext(), StaffFragment.this);
                dialog.show();
            }
        });
        LinearLayout cardsContainer = view.findViewById(R.id.staff_cards_container);
        for(int i = 0; i<10; i++)
        {
        StaffCardGenerator.createCompetitorAnalysisCard(getContext(), cardsContainer);
        }
        return view;
    }

    @Override
    public void onOptionsApplied(String surname, String firstName, String thirdName, String role, String login, String password) {

        CreateStaffRequest request = new CreateStaffRequest(surname, firstName, thirdName, role, login, password);
        ApiService apiService = RetrofitClient.getApiService();
        Call<CreateStaffResponse> call = apiService.createUser(request);
        call.enqueue(new Callback<CreateStaffResponse>() {
            @Override
            public void onResponse(Call<CreateStaffResponse> call, Response<CreateStaffResponse> response) {
                if (response.isSuccessful()) {
                    CreateStaffResponse createStaffResponse = response.body();
                    if (createStaffResponse != null && response.code() == 201) {

                        Toast.makeText(requireContext(), "Сотрудник " +
                                createStaffResponse.getSurname() + " " +
                                createStaffResponse.getFirstName() +
                                " создан", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(requireContext(),
                                "Ошибка: " + createStaffResponse.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    if(response.code() == 401){
                        showError("Method is not allowed");
                    }
                    String errorMessage = "Ошибка при добавлении сотрудника"; // Сообщение по умолчанию

                    if (response.errorBody() != null) {
                        // Пытаемся распарсить ошибку
                        try {
                            JsonObject errorJson = new JsonParser().parse(response.errorBody().string()).getAsJsonObject();
                            if (errorJson.has("Message")) {
                                errorMessage = errorJson.get("Message").getAsString();
                            }
                        } catch (Exception e) {
                            Log.e("API_ERROR", "Ошибка парсинга ответа", e);
                        }
                    }
                    showError(errorMessage);
                }
            }

            @Override
            public void onFailure(Call<CreateStaffResponse> call, Throwable t) {
                Log.e("API",t.getMessage());
                                Snackbar.make(getView(), t.getMessage(), Snackbar.LENGTH_LONG)
                        .setAction("Action", null)
                        .setAnchorView(R.id.fab).show();
            }
        });
    }
    private void showError(String message) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
    }
}