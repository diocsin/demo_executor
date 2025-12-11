package com.example.demo_executor.dto;

import java.time.LocalDateTime;

/**
 * DTO для результата выполнения задачи
 */
public class TaskResult {
    private String taskId;
    private String status;
    private String message;
    private LocalDateTime completedAt;
    private long executionTimeMs;

    public TaskResult() {
    }

    public TaskResult(String taskId, String status, String message, LocalDateTime completedAt, long executionTimeMs) {
        this.taskId = taskId;
        this.status = status;
        this.message = message;
        this.completedAt = completedAt;
        this.executionTimeMs = executionTimeMs;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public long getExecutionTimeMs() {
        return executionTimeMs;
    }

    public void setExecutionTimeMs(long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }
}

