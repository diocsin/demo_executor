package com.example.demo_executor.service;

import com.example.demo_executor.dto.TaskResult;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Интерфейс для работы с асинхронными задачами
 */
public interface TaskService {
    
    /**
     * Простая асинхронная задача без возвращаемого значения
     * 
     * @param taskId идентификатор задачи
     * @param delayMs задержка выполнения в миллисекундах
     */
    void executeSimpleTask(String taskId, int delayMs);
    
    /**
     * Асинхронная задача с возвращаемым значением
     * 
     * @param taskId идентификатор задачи
     * @param delayMs задержка выполнения в миллисекундах
     * @return CompletableFuture с результатом выполнения задачи
     */
    CompletableFuture<TaskResult> executeTaskWithResult(String taskId, int delayMs);
    
    /**
     * Параллельная обработка списка задач
     * 
     * @param taskIds список идентификаторов задач
     * @param delayMs задержка выполнения каждой задачи в миллисекундах
     * @return список CompletableFuture с результатами выполнения задач
     */
    List<CompletableFuture<TaskResult>> executeParallelTasks(List<String> taskIds, int delayMs);
}

