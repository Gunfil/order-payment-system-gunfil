package dev.sorokin.tasks;

import dev.sorokin.domain.pay.OrderProcessor;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
class TaskDispatcher {

  private final ExecutorService taskDispatcherThreadPool;
  private final OrderProcessor orderProcessor;
  private final TaskRepository taskRepository;
  private final int maxAttempts;

  public TaskDispatcher(
      ExecutorService taskDispatcherThreadPool,
      OrderProcessor orderProcessor,
      TaskRepository taskRepository,
      @Value("${task-processor.max-attempts}") int maxAttempts) {
    this.taskDispatcherThreadPool = taskDispatcherThreadPool;
    this.orderProcessor = orderProcessor;
    this.taskRepository = taskRepository;
    this.maxAttempts = maxAttempts;
  }

  void handle(TaskEntity task) {
    CompletableFuture.supplyAsync(() -> orderProcessor.process(task.getOrderId()), taskDispatcherThreadPool)
        .thenAccept(result -> handleProcessingResult(result, task))
        .exceptionally(ex -> handleProcessingException(ex, task));
  }

  private void handleProcessingResult(ProcessingResult result, TaskEntity task) {
    log.info("Результат обработки заказа: taskId={}, orderId={}, result={}", task.getId(), task.getOrderId(), result);
    switch (result) {
      case SUCCESS -> handleTaskSucceeded(task);
      case RETRYABLE_ERROR -> scheduleTaskRetry(task);
      case NON_RETRYABLE_ERROR -> handleTaskFailed(task);
    }
  }

  private void handleTaskSucceeded(TaskEntity task) {
    task.complete();
    taskRepository.save(task);
  }

  private void scheduleTaskRetry(TaskEntity task) {
    if (task.getAttempts() >= maxAttempts) {
      task.failed();
      log.info("Задача достигла лимита повторных попыток обработки: taskId={}", task.getId());
    } else {
      task.retry();
      log.info("Запланирована повторная обработка задачи: taskId={}", task.getId());
    }
    taskRepository.save(task);
  }

  private void handleTaskFailed(TaskEntity task) {
    task.failed();
    taskRepository.save(task);
  }

  private Void handleProcessingException(Throwable ex, TaskEntity task) {
    log.error("Задача не выполнилась из-за ошибки: taskId={}", task.getId(), ex);
    scheduleTaskRetry(task);
    return null;
  }

}
