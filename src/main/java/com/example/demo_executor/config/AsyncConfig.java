package com.example.demo_executor.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * Конфигурация ThreadPoolTaskExecutor для асинхронных задач
     * 
     * @return Executor с настроенным пулом потоков
     */
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // Минимальное количество потоков в пуле
        executor.setCorePoolSize(5);
        
        // Максимальное количество потоков в пуле
        executor.setMaxPoolSize(10);
        
        // Размер очереди задач
        executor.setQueueCapacity(100);
        
        // Имя префикса для потоков (для отладки)
        executor.setThreadNamePrefix("async-task-");
        
        // Инициализация пула потоков
        executor.initialize();
        
        return executor;
    }
}

