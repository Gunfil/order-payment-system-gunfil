package dev.sorokin.tasks;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TaskCreator {

  private final TaskRepository taskRepository;

  public long create(UUID orderId) {
    TaskEntity task = TaskEntity.builder()
        .orderId(orderId)
        .status(TaskStatus.NEW)
        .step(Step.AUTH)
        .build();
    TaskEntity savedTask = taskRepository.save(task);

    return savedTask.getId();
  }
}
