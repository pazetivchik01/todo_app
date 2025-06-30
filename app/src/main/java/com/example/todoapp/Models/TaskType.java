package com.example.todoapp.Models;

import com.google.gson.annotations.SerializedName;

public class TaskType {
    @SerializedName("type_id")
    private int typeId;
    @SerializedName("type_name")
    private String typeName;
    @SerializedName("is_accessible")
    private String isAccessible;

    public int getTypeId() {
        return typeId;
    }

    public void setTypeId(int typeId) {
        this.typeId = typeId;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getIsAccessible() {
        return isAccessible;
    }

    public void setIsAccessible(String isAccessible) {
        this.isAccessible = isAccessible;
    }
}
