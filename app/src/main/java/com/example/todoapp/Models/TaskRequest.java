package com.example.todoapp.Models;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class TaskRequest {
    @SerializedName("task_id")
    public int taskId;
    @SerializedName("title")
    private String title;
    @SerializedName("description")
    private String description;
    @SerializedName("due_date")
    private String dueDate;
    @SerializedName("due_time")
    private String dueTime;
    @SerializedName("start_date")
    private String startDate;
    @SerializedName("is_important")
    private boolean isImportant;
    @SerializedName("type_id")
    private int typeId;
    @SerializedName("status")
    private boolean status;
    @SerializedName("completed_at")
    private String completedAt;
    @SerializedName("is_confirmed")
    private boolean isConfirmed;
    private List<Task.TaskAssignments> assignments;
    public TaskRequest(int taskId, String title, String description, String dueDate, String dueTime,
                       String startDate, boolean isImportant, int typeId, boolean status,
                       String completedAt, boolean isConfirmed,
                       List<Task.TaskAssignments> assignments){
        this.taskId = taskId;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.dueTime = dueTime;
        this.startDate = startDate;
        this.isImportant = isImportant;
        this.typeId = typeId;
        this.status = status;
        this.completedAt = completedAt;
        this.isConfirmed = isConfirmed;
        this.assignments = assignments;
    }

    public TaskRequest(String taskTitle, String taskDescription, int taskType, boolean important, String startDate, String endDate, String endTimeStr, List<Task.TaskAssignments> assignments) {
        this.title = taskTitle;
        this.description = taskDescription;
        this.typeId = taskType;
        this.isImportant = important;
        this.dueDate = endDate;
        this.dueTime = endTimeStr;
        this.startDate = startDate;
        this.assignments = assignments;
    }
}
