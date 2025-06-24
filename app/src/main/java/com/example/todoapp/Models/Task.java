package com.example.todoapp.Models;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Task {
    @SerializedName("task_id")
    private int taskId;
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
    @SerializedName("created_at")
    private String createdAt;
    @SerializedName("created_by")
    private int createdBy;
    @SerializedName("completed_at")
    private String completedAt;
    @SerializedName("is_confirmed")
    private boolean idConfirmed;
    private List<TaskAssignments> assignments;

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getDueTime() {
        return dueTime;
    }

    public void setDueTime(String dueTime) {
        this.dueTime = dueTime;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public boolean isImportant() {
        return isImportant;
    }

    public void setImportant(boolean important) {
        isImportant = important;
    }

    public int getTypeId() {
        return typeId;
    }

    public void setTypeId(int typeId) {
        this.typeId = typeId;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    public String getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(String completedAt) {
        this.completedAt = completedAt;
    }

    public boolean isIdConfirmed() {
        return idConfirmed;
    }

    public void setIdConfirmed(boolean idConfirmed) {
        this.idConfirmed = idConfirmed;
    }

    public List<TaskAssignments> getAssignments() {
        return assignments;
    }

    public void setAssignments(List<TaskAssignments> assignments) {
        this.assignments = assignments;
    }

    public class TaskAssignments{
        @SerializedName("assignment_id")
        private int assignmentId;
        @SerializedName("task_id")
        private int taskId;
        @SerializedName("user_id")
        private int userId;
        @SerializedName("assigned_at")
        private String assignedAt;
        @SerializedName("assigned_by")
        private int assignedBy;
        @SerializedName("to_delete")
        private boolean toDelete;

        public int getAssignmentId() {
            return assignmentId;
        }

        public void setAssignmentId(int assignmentId) {
            this.assignmentId = assignmentId;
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

        public String getAssignedAt() {
            return assignedAt;
        }

        public void setAssignedAt(String assignedAt) {
            this.assignedAt = assignedAt;
        }

        public int getAssignedBy() {
            return assignedBy;
        }

        public void setAssignedBy(int assignedBy) {
            this.assignedBy = assignedBy;
        }

        public boolean isToDelete() {
            return toDelete;
        }

        public void setToDelete(boolean toDelete) {
            this.toDelete = toDelete;
        }
    }
}
