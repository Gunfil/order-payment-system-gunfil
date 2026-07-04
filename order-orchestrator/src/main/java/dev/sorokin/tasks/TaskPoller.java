package dev.sorokin.tasks;

import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Slf4j
@RequiredArgsConstructor
@Component
class TaskPoller {

  private final TaskRepository taskRepository;
  private final TransactionTemplate transactionTemplate;
  private final TaskPollerProperties properties;
  private final TaskDispatcher taskDispatcher;

  @Scheduled(fixedDelayString = "${task-processor.poller.periodicity}")
  public void poll() {
    List<TaskEntity> tasks = pickTasks();
    if (tasks.isEmpty()) {
      return;
    }
    List<Long> taskIds = tasks.stream()
        .map(TaskEntity::getId)
        .toList();
    log.info("Выбраны задачи: count={}, ids={}", tasks.size(), taskIds);

    for (TaskEntity task : tasks) {
      taskDispatcher.handle(task);
    }
  }

  private List<TaskEntity> pickTasks() {
    return transactionTemplate.execute(status -> {
      List<TaskEntity> tasks = taskRepository.pickTasks(properties.getBatchSize());
      OffsetDateTime nextProcessingTime = OffsetDateTime.now().plus(properties.getProcessingTimeOffset());
      for (TaskEntity task : tasks) {
        task.pick(nextProcessingTime);
      }
      taskRepository.saveAll(tasks);

      return tasks;
    });
  }

}
