package com.example.demo_executor.service;

import com.example.demo_executor.dto.TaskResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Реализация сервиса для работы с асинхронными задачами
 * Демонстрирует использование аннотации @Async
 */
@Service
public class TaskServiceImpl implements TaskService {

    private static final Logger logger = LoggerFactory.getLogger(TaskServiceImpl.class);

    /**
     * Простая асинхронная задача без возвращаемого значения
     * Метод выполняется в отдельном потоке из пула
     */
    @Override
    @Async("taskExecutor")
    public void executeSimpleTask(String taskId, int delayMs) {
        logger.info("Начало выполнения задачи: {}", taskId);
        logger.info("Поток выполнения: {}", Thread.currentThread().getName());
        
        try {
            // Имитация долгой операции
            Thread.sleep(delayMs);
            logger.info("Задача {} выполнена успешно", taskId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Задача {} прервана", taskId, e);
        }
    }

    /**
     * Асинхронная задача с возвращаемым значением
     * Возвращает CompletableFuture для получения результата
     */
    @Override
    @Async("taskExecutor")
    public CompletableFuture<TaskResult> executeTaskWithResult(String taskId, int delayMs) {
        logger.info("Начало выполнения задачи с результатом: {}", taskId);
        logger.info("Поток выполнения: {}", Thread.currentThread().getName());
        
        long startTime = System.currentTimeMillis();
        
        try {
            // Имитация долгой операции
            Thread.sleep(delayMs);
            
            long executionTime = System.currentTimeMillis() - startTime;
            TaskResult result = new TaskResult(
                taskId,
                "SUCCESS",
                "Задача выполнена успешно",
                LocalDateTime.now(),
                executionTime
            );
            
            logger.info("Задача {} выполнена за {} мс", taskId, executionTime);
            return CompletableFuture.completedFuture(result);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            long executionTime = System.currentTimeMillis() - startTime;
            TaskResult result = new TaskResult(
                taskId,
                "FAILED",
                "Задача прервана: " + e.getMessage(),
                LocalDateTime.now(),
                executionTime
            );
            logger.error("Задача {} прервана", taskId, e);
            return CompletableFuture.completedFuture(result);
        }
    }

    /**
     * Параллельная обработка списка задач
     * Каждая задача выполняется асинхронно
     */
    @Override
    public List<CompletableFuture<TaskResult>> executeParallelTasks(List<String> taskIds, int delayMs) {
        logger.info("Начало параллельной обработки {} задач", taskIds.size());
        logger.info("Поток инициации: {}", Thread.currentThread().getName());
        
        List<CompletableFuture<TaskResult>> futures = new ArrayList<>();
        
        for (String taskId : taskIds) {
            // Каждый вызов выполняется асинхронно
            CompletableFuture<TaskResult> future = executeTaskWithResult(taskId, delayMs);
            futures.add(future);
        }
        
        logger.info("Все задачи запущены асинхронно");
        return futures;
    }
}

