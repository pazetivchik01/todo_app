package com.example.todoapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todoapp.Models.User;

import java.util.List;

public class StaffAdapter extends RecyclerView.Adapter<StaffAdapter.ViewHolder> {
    private List<User> users;

    public StaffAdapter(List<User> users) {
        this.users = users;
    }

    public void updateList(List<User> newList) {
        users = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.staff_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = users.get(position);
        holder.bind(user);
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName, tvRole, tvLogin;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_name_staff);
            tvRole = itemView.findViewById(R.id.role);
            tvLogin = itemView.findViewById(R.id.role);
        }

        void bind(User user) {
            tvName.setText(user.getSurname() + " " + user.getFirstName());
            tvRole.setText(user.getRole());
            tvLogin.setText(user.getLogin());
        }
    }
}