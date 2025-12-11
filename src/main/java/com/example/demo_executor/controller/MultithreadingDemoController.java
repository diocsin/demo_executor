package com.example.demo_executor.controller;

import com.example.demo_executor.dto.ProcessingRequest;
import com.example.demo_executor.dto.TaskResult;
import com.example.demo_executor.service.DataProcessingService;
import com.example.demo_executor.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * REST контроллер для демонстрации многопоточности в Spring
 */
@RestController
@RequestMapping("/api")
public class MultithreadingDemoController {

    private static final Logger logger = LoggerFactory.getLogger(MultithreadingDemoController.class);

    private final TaskService taskService;
    private final DataProcessingService dataProcessingService;

    public MultithreadingDemoController(TaskService taskService, DataProcessingService dataProcessingService) {
        this.taskService = taskService;
        this.dataProcessingService = dataProcessingService;
    }

    /**
     * Эндпоинт для демонстрации простой асинхронной задачи
     * GET /api/async/simple?taskId=task1&delayMs=2000
     */
    @GetMapping("/async/simple")
    public ResponseEntity<String> executeSimpleTask(
            @RequestParam String taskId,
            @RequestParam(defaultValue = "1000") int delayMs) {
        
        logger.info("Запрос на выполнение простой асинхронной задачи: {}", taskId);
        logger.info("Поток контроллера: {}", Thread.currentThread().getName());
        
        // Задача выполняется асинхронно, контроллер сразу возвращает ответ
        taskService.executeSimpleTask(taskId, delayMs);
        
        return ResponseEntity.ok("Задача " + taskId + " запущена асинхронно. Проверьте логи для результата.");
    }

    /**
     * Эндпоинт для демонстрации асинхронной задачи с результатом
     * GET /api/async/with-result?taskId=task1&delayMs=2000
     */
    @GetMapping("/async/with-result")
    public ResponseEntity<TaskResult> executeTaskWithResult(
            @RequestParam String taskId,
            @RequestParam(defaultValue = "1000") int delayMs) {
        
        logger.info("Запрос на выполнение задачи с результатом: {}", taskId);
        logger.info("Поток контроллера: {}", Thread.currentThread().getName());
        
        try {
            // Ожидаем результат асинхронной задачи
            CompletableFuture<TaskResult> future = taskService.executeTaskWithResult(taskId, delayMs);
            TaskResult result = future.get(); // Блокируем до получения результата
            
            logger.info("Результат получен: {}", result.getStatus());
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            logger.error("Ошибка при выполнении задачи", e);
            TaskResult errorResult = new TaskResult(
                taskId,
                "ERROR",
                "Ошибка: " + e.getMessage(),
                null,
                0
            );
            return ResponseEntity.internalServerError().body(errorResult);
        }
    }

    /**
     * Эндпоинт для демонстрации параллельной обработки задач
     * POST /api/async/parallel
     * Body: ["task1", "task2", "task3"]
     */
    @PostMapping("/async/parallel")
    public ResponseEntity<List<TaskResult>> executeParallelTasks(
            @RequestBody List<String> taskIds,
            @RequestParam(defaultValue = "1000") int delayMs) {
        
        logger.info("Запрос на параллельную обработку {} задач", taskIds.size());
        logger.info("Поток контроллера: {}", Thread.currentThread().getName());
        
        try {
            // Запускаем все задачи параллельно
            List<CompletableFuture<TaskResult>> futures = taskService.executeParallelTasks(taskIds, delayMs);
            
            // Ждем завершения всех задач и собираем результаты
            List<TaskResult> results = futures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());
            
            logger.info("Все {} задач завершены", results.size());
            return ResponseEntity.ok(results);
            
        } catch (Exception e) {
            logger.error("Ошибка при параллельной обработке задач", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Эндпоинт для демонстрации цепочки асинхронных операций
     * POST /api/completable-future/chain
     * Body: ["data1", "data2", "data3"]
     */
    @PostMapping("/completable-future/chain")
    public ResponseEntity<String> processDataChain(@RequestBody List<String> data) {
        logger.info("Запрос на обработку данных цепочкой операций");
        logger.info("Поток контроллера: {}", Thread.currentThread().getName());
        
        try {
            CompletableFuture<String> future = dataProcessingService.processDataChain(data);
            String result = future.get();
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            logger.error("Ошибка при обработке данных", e);
            return ResponseEntity.internalServerError().body("Ошибка: " + e.getMessage());
        }
    }

    /**
     * Эндпоинт для демонстрации параллельного выполнения нескольких задач
     * POST /api/completable-future/parallel
     * Body: [["data1", "data2"], ["data3", "data4"], ["data5"]]
     */
    @PostMapping("/completable-future/parallel")
    public ResponseEntity<String> processDataParallel(@RequestBody List<List<String>> dataList) {
        logger.info("Запрос на параллельную обработку {} наборов данных", dataList.size());
        logger.info("Поток контроллера: {}", Thread.currentThread().getName());
        
        try {
            CompletableFuture<String> future = dataProcessingService.processDataParallel(dataList);
            String result = future.get();
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            logger.error("Ошибка при параллельной обработке данных", e);
            return ResponseEntity.internalServerError().body("Ошибка: " + e.getMessage());
        }
    }

    /**
     * Эндпоинт для демонстрации обработки ошибок
     * POST /api/completable-future/error-handling
     * Body: ["data1", "data2"] или [] для демонстрации ошибки
     */
    @PostMapping("/completable-future/error-handling")
    public ResponseEntity<String> processDataWithErrorHandling(@RequestBody List<String> data) {
        logger.info("Запрос на обработку данных с обработкой ошибок");
        logger.info("Поток контроллера: {}", Thread.currentThread().getName());
        
        try {
            CompletableFuture<String> future = dataProcessingService.processDataWithErrorHandling(data);
            String result = future.get();
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            logger.error("Ошибка при обработке данных", e);
            return ResponseEntity.internalServerError().body("Ошибка: " + e.getMessage());
        }
    }
}

