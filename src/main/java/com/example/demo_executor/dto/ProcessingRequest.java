package com.example.demo_executor.dto;

import java.util.List;

/**
 * DTO для запроса на обработку данных
 */
public class ProcessingRequest {
    private List<String> data;
    private int delayMs;

    public ProcessingRequest() {
    }

    public ProcessingRequest(List<String> data, int delayMs) {
        this.data = data;
        this.delayMs = delayMs;
    }

    public List<String> getData() {
        return data;
    }

    public void setData(List<String> data) {
        this.data = data;
    }

    public int getDelayMs() {
        return delayMs;
    }

    public void setDelayMs(int delayMs) {
        this.delayMs = delayMs;
    }
}

