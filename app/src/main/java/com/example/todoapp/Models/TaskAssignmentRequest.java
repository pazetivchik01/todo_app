package com.example.todoapp.Models;

import com.google.gson.annotations.SerializedName;

public class TaskAssignmentRequest {
    @SerializedName("assignment_id")
    private int assignmentId;
    @SerializedName("task_id")
    private int taskId;
    @SerializedName("user_id")
    private int userId;
    @SerializedName("assigned_at")
    private int assignedAt;
    @SerializedName("assigned_by")
    private int assignedBy;
    @SerializedName("to_delete")
    private boolean toDelete;

    public TaskAssignmentRequest(int assignmentId, int taskId, int userId, int assignedAt,
                                 int assignedBy, boolean toDelete){
        this.assignmentId = assignmentId;
        this.taskId = taskId;
        this.userId = userId;
        this.assignedAt = assignedAt;
        this.assignedBy = assignedBy;
        this.toDelete = toDelete;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getAssignedBy() {
        return assignedBy;
    }

    public void setAssignedBy(int assignedBy) {
        this.assignedBy = assignedBy;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int assignmentId) {
        this.assignmentId = assignmentId;
    }

    public int getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(int assignedAt) {
        this.assignedAt = assignedAt;
    }

    public boolean isToDelete() {
        return toDelete;
    }

    public void setToDelete(boolean toDelete) {
        this.toDelete = toDelete;
    }
}
