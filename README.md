# Пример многопоточности в Spring Boot

Учебный проект, демонстрирующий различные способы работы с многопоточностью в Spring Boot приложении.

## 📚 О проекте

Этот проект создан для изучения основных концепций многопоточности в Spring Framework:
- Асинхронное выполнение задач с помощью `@Async`
- Управление пулом потоков через `ThreadPoolTaskExecutor`
- Композиция асинхронных операций с `CompletableFuture`
- Параллельная обработка данных
- Обработка ошибок в асинхронном коде

## 🏗️ Архитектура проекта

```
src/main/java/com/example/demo_executor/
├── config/
│   └── AsyncConfig.java              # Конфигурация пула потоков
├── controller/
│   └── MultithreadingDemoController.java  # REST API эндпоинты
├── dto/
│   ├── TaskResult.java               # DTO для результата задачи
│   └── ProcessingRequest.java        # DTO для запроса обработки
├── service/
│   ├── TaskService.java              # Интерфейс для @Async задач
│   ├── TaskServiceImpl.java          # Реализация @Async методов
│   ├── DataProcessingService.java    # Интерфейс для CompletableFuture
│   └── DataProcessingServiceImpl.java # Реализация CompletableFuture
└── DemoExecutorApplication.java      # Главный класс приложения
```

## 🔧 Основные компоненты

### 1. AsyncConfig

Конфигурационный класс, который настраивает пул потоков для асинхронных задач:

```java
@Configuration
@EnableAsync
public class AsyncConfig {
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);      // Минимум потоков
        executor.setMaxPoolSize(10);      // Максимум потоков
        executor.setQueueCapacity(100);   // Размер очереди
        executor.setThreadNamePrefix("async-task-");
        return executor;
    }
}
```

**Параметры пула:**
- `corePoolSize` - минимальное количество потоков, которые всегда активны
- `maxPoolSize` - максимальное количество потоков в пуле
- `queueCapacity` - размер очереди задач, ожидающих выполнения

### 2. TaskService / TaskServiceImpl

Демонстрирует использование аннотации `@Async` для асинхронного выполнения методов.

**Основные методы:**

- `executeSimpleTask()` - простая асинхронная задача без возвращаемого значения
- `executeTaskWithResult()` - асинхронная задача, возвращающая `CompletableFuture<TaskResult>`
- `executeParallelTasks()` - параллельная обработка списка задач

**Как работает @Async:**
```java
@Async("taskExecutor")
public void executeSimpleTask(String taskId, int delayMs) {
    // Этот метод выполнится в отдельном потоке из пула
    // Контроллер не будет ждать завершения
}
```

### 3. DataProcessingService / DataProcessingServiceImpl

Демонстрирует работу с `CompletableFuture` для композиции асинхронных операций.

**Основные методы:**

- `processDataChain()` - цепочка асинхронных операций (thenApply, thenCompose)
- `processDataParallel()` - параллельное выполнение нескольких задач (allOf)
- `processDataWithErrorHandling()` - обработка ошибок (handle)

**Пример цепочки операций:**
```java
return CompletableFuture
    .supplyAsync(() -> filter(data))           // Шаг 1: фильтрация
    .thenApply(filtered -> transform(filtered)) // Шаг 2: преобразование
    .thenCompose(transformed -> processAsync(transformed)) // Шаг 3: асинхронная обработка
    .thenApply(result -> format(result));       // Шаг 4: форматирование
```

## 🚀 Запуск проекта

### Требования
- Java 21
- Gradle

### Запуск

1. Соберите проект:
```bash
./gradlew build
```

2. Запустите приложение:
```bash
./gradlew bootRun
```

Приложение будет доступно по адресу: `http://localhost:8080`

## 📡 API Эндпоинты

### 1. Простая асинхронная задача

**GET** `/api/async/simple`

Запускает асинхронную задачу без ожидания результата.

**Параметры:**
- `taskId` (обязательный) - идентификатор задачи
- `delayMs` (опциональный, по умолчанию 1000) - задержка в миллисекундах

**Пример:**
```bash
curl "http://localhost:8080/api/async/simple?taskId=task1&delayMs=2000"
```

**Ответ:** Задача запущена асинхронно. Проверьте логи для результата.

### 2. Асинхронная задача с результатом

**GET** `/api/async/with-result`

Запускает асинхронную задачу и ждет результата.

**Параметры:**
- `taskId` (обязательный) - идентификатор задачи
- `delayMs` (опциональный, по умолчанию 1000) - задержка в миллисекундах

**Пример:**
```bash
curl "http://localhost:8080/api/async/with-result?taskId=task1&delayMs=2000"
```

**Ответ:**
```json
{
  "taskId": "task1",
  "status": "SUCCESS",
  "message": "Задача выполнена успешно",
  "completedAt": "2024-01-15T10:30:45",
  "executionTimeMs": 2001
}
```

### 3. Параллельная обработка задач

**POST** `/api/async/parallel`

Запускает несколько задач параллельно.

**Параметры:**
- Body: JSON массив идентификаторов задач `["task1", "task2", "task3"]`
- `delayMs` (query parameter, опциональный, по умолчанию 1000) - задержка для каждой задачи

**Пример:**
```bash
curl -X POST "http://localhost:8080/api/async/parallel?delayMs=1000" \
  -H "Content-Type: application/json" \
  -d '["task1", "task2", "task3"]'
```

**Ответ:** Массив результатов выполнения всех задач.

### 4. Цепочка асинхронных операций

**POST** `/api/completable-future/chain`

Демонстрирует последовательную цепочку асинхронных операций.

**Параметры:**
- Body: JSON массив данных `["data1", "data2", "data3"]`

**Пример:**
```bash
curl -X POST "http://localhost:8080/api/completable-future/chain" \
  -H "Content-Type: application/json" \
  -d '["data1", "data2", "data3"]'
```

**Ответ:** Обработанная строка данных.

### 5. Параллельное выполнение задач

**POST** `/api/completable-future/parallel`

Демонстрирует параллельное выполнение нескольких наборов данных.

**Параметры:**
- Body: JSON массив массивов `[["data1", "data2"], ["data3", "data4"], ["data5"]]`

**Пример:**
```bash
curl -X POST "http://localhost:8080/api/completable-future/parallel" \
  -H "Content-Type: application/json" \
  -d '[["data1", "data2"], ["data3", "data4"], ["data5"]]'
```

**Ответ:** Объединенный результат всех параллельных операций.

### 6. Обработка ошибок

**POST** `/api/completable-future/error-handling`

Демонстрирует обработку ошибок в асинхронном коде.

**Параметры:**
- Body: JSON массив данных `["data1", "data2"]` или `[]` для демонстрации ошибки

**Пример:**
```bash
# Успешная обработка
curl -X POST "http://localhost:8080/api/completable-future/error-handling" \
  -H "Content-Type: application/json" \
  -d '["data1", "data2"]'

# Демонстрация ошибки
curl -X POST "http://localhost:8080/api/completable-future/error-handling" \
  -H "Content-Type: application/json" \
  -d '[]'
```

## 📖 Ключевые концепции

### @Async

Аннотация Spring, которая позволяет выполнять методы асинхронно в отдельном потоке.

**Особенности:**
- Метод должен быть публичным
- Вызов должен происходить из другого класса (не из того же класса)
- Может возвращать `void` или `CompletableFuture<T>`
- Можно указать конкретный Executor через параметр аннотации

### ThreadPoolTaskExecutor

Реализация Spring для управления пулом потоков. Позволяет:
- Контролировать количество потоков
- Настраивать очередь задач
- Управлять жизненным циклом потоков

### CompletableFuture

Класс Java для работы с асинхронными вычислениями. Позволяет:
- Создавать цепочки операций
- Комбинировать результаты нескольких задач
- Обрабатывать ошибки
- Параллельно выполнять независимые задачи

**Основные методы:**
- `supplyAsync()` - создает CompletableFuture с асинхронным выполнением
- `thenApply()` - применяет функцию к результату
- `thenCompose()` - объединяет два CompletableFuture
- `allOf()` - ждет завершения всех CompletableFuture
- `handle()` - обрабатывает результат или ошибку

## 🔍 Наблюдение за выполнением

Все методы логируют информацию о потоке выполнения. В логах вы увидите:
- Имя потока, который выполняет операцию
- Время выполнения задач
- Последовательность операций

**Пример логов:**
```
2024-01-15 10:30:45 [http-nio-8080-exec-1] INFO  MultithreadingDemoController - Запрос на выполнение задачи с результатом: task1
2024-01-15 10:30:45 [async-task-1] INFO  TaskServiceImpl - Начало выполнения задачи с результатом: task1
2024-01-15 10:30:47 [async-task-1] INFO  TaskServiceImpl - Задача task1 выполнена за 2001 мс
```

Обратите внимание, что запрос обрабатывается потоком `http-nio-8080-exec-1`, а задача выполняется в потоке `async-task-1`.

## 🎓 Учебные цели

После изучения этого проекта вы должны понимать:

1. **Как настроить пул потоков** для асинхронных задач в Spring
2. **Как использовать @Async** для асинхронного выполнения методов
3. **Как работать с CompletableFuture** для композиции асинхронных операций
4. **Как обрабатывать ошибки** в асинхронном коде
5. **Как организовать параллельную обработку** данных
6. **Разницу между синхронным и асинхронным** выполнением

## 📝 Дополнительные задания

1. Измените параметры пула потоков и посмотрите, как это влияет на производительность
2. Добавьте новый эндпоинт, который демонстрирует `CompletableFuture.anyOf()`
3. Реализуйте отмену задачи через `CompletableFuture.cancel()`
4. Добавьте метрики для отслеживания времени выполнения задач
5. Реализуйте обработку таймаутов для асинхронных операций

## 🔗 Полезные ссылки

- [Spring Async Documentation](https://docs.spring.io/spring-framework/reference/integration/scheduling.html#scheduling-annotation-support-async)
- [CompletableFuture JavaDoc](https://docs.oracle.com/javase/8/docs/api/java/util/concurrent/CompletableFuture.html)
- [ThreadPoolTaskExecutor Documentation](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/scheduling/concurrent/ThreadPoolTaskExecutor.html)

