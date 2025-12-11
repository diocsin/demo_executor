package com.example.demo_executor.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Реализация сервиса для обработки данных с использованием CompletableFuture
 * Демонстрирует композицию асинхронных операций
 */
@Service
public class DataProcessingServiceImpl implements DataProcessingService {

    private static final Logger logger = LoggerFactory.getLogger(DataProcessingServiceImpl.class);

    /**
     * Цепочка асинхронных операций
     * Демонстрирует thenApply, thenCompose для последовательной обработки
     */
    @Override
    public CompletableFuture<String> processDataChain(List<String> data) {
        logger.info("Начало цепочки обработки данных. Поток: {}", Thread.currentThread().getName());
        
        return CompletableFuture
            .supplyAsync(() -> {
                logger.info("Шаг 1: Фильтрация данных. Поток: {}", Thread.currentThread().getName());
                return data.stream()
                    .filter(item -> item != null && !item.isEmpty())
                    .collect(Collectors.toList());
            })
            .thenApply(filtered -> {
                logger.info("Шаг 2: Преобразование данных. Поток: {}", Thread.currentThread().getName());
                return filtered.stream()
                    .map(String::toUpperCase)
                    .collect(Collectors.toList());
            })
            .thenCompose(transformed -> {
                logger.info("Шаг 3: Асинхронная обработка. Поток: {}", Thread.currentThread().getName());
                return processAsync(transformed);
            })
            .thenApply(result -> {
                logger.info("Шаг 4: Формирование результата. Поток: {}", Thread.currentThread().getName());
                return String.join(", ", result);
            });
    }

    /**
     * Параллельное выполнение нескольких задач обработки
     * Демонстрирует allOf для ожидания завершения всех задач
     */
    @Override
    public CompletableFuture<String> processDataParallel(List<List<String>> dataList) {
        logger.info("Начало параллельной обработки {} наборов данных", dataList.size());
        logger.info("Поток инициации: {}", Thread.currentThread().getName());
        
        // Создаем список CompletableFuture для каждого набора данных
        List<CompletableFuture<String>> futures = dataList.stream()
            .map(data -> CompletableFuture.supplyAsync(() -> {
                logger.info("Обработка набора данных. Поток: {}", Thread.currentThread().getName());
                try {
                    Thread.sleep(500); // Имитация обработки
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return String.join("-", data);
            }))
            .collect(Collectors.toList());
        
        // Ждем завершения всех задач и объединяем результаты
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
            .thenApply(v -> {
                logger.info("Все задачи завершены. Объединение результатов. Поток: {}", 
                    Thread.currentThread().getName());
                return futures.stream()
                    .map(CompletableFuture::join)
                    .collect(Collectors.joining(" | "));
            });
    }

    /**
     * Обработка данных с обработкой ошибок
     * Демонстрирует handle для обработки исключений
     */
    @Override
    public CompletableFuture<String> processDataWithErrorHandling(List<String> data) {
        logger.info("Начало обработки с обработкой ошибок. Поток: {}", Thread.currentThread().getName());
        
        return CompletableFuture
            .supplyAsync(() -> {
                logger.info("Обработка данных. Поток: {}", Thread.currentThread().getName());
                
                // Имитация возможной ошибки
                if (data == null || data.isEmpty()) {
                    throw new IllegalArgumentException("Данные не могут быть пустыми");
                }
                
                // Имитация обработки
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                
                return data.stream()
                    .map(String::toUpperCase)
                    .collect(Collectors.joining(", "));
            })
            .handle((result, throwable) -> {
                if (throwable != null) {
                    logger.error("Ошибка при обработке данных: {}", throwable.getMessage());
                    return "Ошибка обработки: " + throwable.getMessage();
                }
                return "Результат: " + result;
            });
    }

    /**
     * Вспомогательный метод для асинхронной обработки
     */
    @Async("taskExecutor")
    public CompletableFuture<List<String>> processAsync(List<String> data) {
        logger.info("Асинхронная обработка. Поток: {}", Thread.currentThread().getName());
        try {
            Thread.sleep(200); // Имитация обработки
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return CompletableFuture.completedFuture(data);
    }
}

