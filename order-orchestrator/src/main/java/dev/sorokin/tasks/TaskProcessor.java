package dev.sorokin.tasks;

import dev.sorokin.domain.OrderEntity;
import dev.sorokin.domain.OrderJpaRepository;
import dev.sorokin.tasks.PaymentOrderException.CapturePaymentError;
import dev.sorokin.tasks.PaymentOrderException.ConcurrentProcessingError;
import dev.sorokin.tasks.PaymentOrderException.ExternalServerError;
import jakarta.annotation.PreDestroy;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.RecoverableDataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Slf4j
@Component
class TaskProcessor {

  private final TaskProcessorProperties properties;
  private final ExecutorService taskProcessorThreadPool;
  private final TaskRepository taskRepository;
  private final OrderJpaRepository orderRepository;
  private final TransactionTemplate transactionTemplate;
  private final Map<Step, PaymentOrderStepProcessor> stepProcessors;

  TaskProcessor(
      TaskProcessorProperties properties,
      TaskRepository taskRepository,
      OrderJpaRepository orderRepository,
      TransactionTemplate transactionTemplate,
      List<PaymentOrderStepProcessor> processors) {
    this.properties = properties;
    this.taskProcessorThreadPool = createExecutorService();
    this.taskRepository = taskRepository;
    this.orderRepository = orderRepository;
    this.transactionTemplate = transactionTemplate;
    this.stepProcessors = processors.stream()
        .collect(Collectors.toMap(PaymentOrderStepProcessor::step, Function.identity()));
  }

  void handle(TaskEntity task) {
    taskProcessorThreadPool.execute(executeTask(task));
  }

  private ExecutorService createExecutorService() {
    int threadPoolSize = properties.getThreadPoolSize();
    BlockingQueue<Runnable> queue = new ArrayBlockingQueue<>(threadPoolSize);
    ThreadFactory factory = Thread.ofPlatform()
        .name("task-processor-", 0)
        .uncaughtExceptionHandler((t, e) -> log.error("Uncaught exception", e))
        .factory();

    return new ThreadPoolExecutor(
        threadPoolSize,
        threadPoolSize,
        0L,
        TimeUnit.MILLISECONDS,
        queue,
        factory,
        new CallerRunsPolicy()
    );
  }

  private Runnable executeTask(TaskEntity task) {
    return () -> {
      Optional<OrderEntity> orderEntity = orderRepository.findById(task.getOrderId());
      if (orderEntity.isEmpty()) {
        log.error("Заказ не найден: id={}", task.getOrderId());
        taskRepository.failed(task.getId(), "Заказ не найден");
        return;
      }

      var order = orderEntity.get();
      try {
        process(task, order);
      } catch (ExternalServerError | CapturePaymentError | RecoverableDataAccessException e) {
        handleRetryableError(task, order, e.getMessage());
      } catch (ConcurrentProcessingError e) {
        log.error(e.getMessage());
      } catch (Exception e) {
        log.error(e.getMessage(), e);
        handleError(task, order, e.getMessage());
      }
    };
  }

  private void process(TaskEntity task, OrderEntity order) {
    var orderPaymentContext = new OrderPaymentContext(order, task.getStep());
    while (orderPaymentContext.getStep() != Step.PROCESSED) {
      PaymentOrderStepProcessor processor = stepProcessors.get(orderPaymentContext.getStep());
      processor.process(orderPaymentContext);
      Step step = orderPaymentContext.getStep();
      transactionTemplate.executeWithoutResult(action -> {
        if (step == Step.PROCESSED) {
          updateTask(() -> taskRepository.complete(task.getId()), task.getId());
        } else {
          updateTask(() -> taskRepository.changeStep(task.getId(), step), task.getId());
        }
        orderRepository.save(order);
      });
    }
  }

  private void handleRetryableError(TaskEntity task, OrderEntity order, String message) {
    transactionTemplate.executeWithoutResult(action -> {
      if (task.getAttempts() >= properties.getMaxAttempts()) {
        updateTask(() -> taskRepository.failed(task.getId(), message), task.getId());
        log.error("Задача достигла лимита повторных попыток обработки: taskId={}", task.getId());
      } else {
        updateTask(() -> taskRepository.scheduleRetry(task.getId(), message), task.getId());
        log.info("Запланирована повторная обработка задачи: taskId={}", task.getId());
      }
      orderRepository.save(order);
    });
  }

  private void handleError(TaskEntity task, OrderEntity order, String message) {
    transactionTemplate.executeWithoutResult(action -> {
      updateTask(() -> taskRepository.failed(task.getId(), message), task.getId());
      orderRepository.save(order);
    });
  }

  private void updateTask(IntSupplier command, long taskId) {
    int changedTaskRowsCount = command.getAsInt();
    if (changedTaskRowsCount != 1) {
      throw new ConcurrentProcessingError(taskId);
    }
  }

  @PreDestroy
  private void preDestroy() {
    taskProcessorThreadPool.shutdown();
    try {
      taskProcessorThreadPool.awaitTermination(30, TimeUnit.SECONDS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
    taskProcessorThreadPool.shutdownNow();
  }
}
