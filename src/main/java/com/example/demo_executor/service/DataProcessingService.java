package com.example.demo_executor.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Интерфейс для обработки данных с использованием CompletableFuture
 */
public interface DataProcessingService {
    
    /**
     * Цепочка асинхронных операций
     * 
     * @param data исходные данные
     * @return CompletableFuture с результатом обработки
     */
    CompletableFuture<String> processDataChain(List<String> data);
    
    /**
     * Параллельное выполнение нескольких задач обработки
     * 
     * @param dataList список наборов данных для обработки
     * @return CompletableFuture с объединенным результатом
     */
    CompletableFuture<String> processDataParallel(List<List<String>> dataList);
    
    /**
     * Обработка данных с обработкой ошибок
     * 
     * @param data данные для обработки
     * @return CompletableFuture с результатом или сообщением об ошибке
     */
    CompletableFuture<String> processDataWithErrorHandling(List<String> data);
}

