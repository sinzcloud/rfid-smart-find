package com.rfid.service;

public class TaskStateRecord {

    private TaskState state;
    private String message;
    private long updatedAt;

    public TaskStateRecord() {
    }

    public TaskStateRecord(TaskState state, String message, long updatedAt) {
        this.state = state;
        this.message = message;
        this.updatedAt = updatedAt;
    }

    public TaskState getState() {
        return state;
    }

    public void setState(TaskState state) {
        this.state = state;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
