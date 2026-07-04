package dev.sorokin.tasks;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tasks")
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
class TaskEntity {

  @Id
  @Column(name = "id", nullable = false, updatable = false)
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "order_id", nullable = false, updatable = false)
  private UUID orderId;

  @Column(name = "status", nullable = false)
  @Enumerated(EnumType.STRING)
  private TaskStatus status;

  @Column(name = "attempts")
  private int attempts;

  @Column(name = "next_attempt_at")
  private OffsetDateTime nextAttemptAt;

  @Column(name = "created_at", nullable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at")
  private OffsetDateTime updatedAt;

  @PrePersist
  public void onCreate() {
    this.createdAt = OffsetDateTime.now();
  }

  @PreUpdate
  public void onUpdate() {
    this.updatedAt = OffsetDateTime.now();
  }

  Long getId() {
    return id;
  }

  UUID getOrderId() {
    return orderId;
  }

  int getAttempts() {
    return attempts;
  }

  void pick(OffsetDateTime nextProcessingTime) {
    nextAttemptAt = nextProcessingTime;
    attempts++;
    status = TaskStatus.IN_PROGRESS;
  }

  void complete() {
    status = TaskStatus.SUCCEEDED;
    nextAttemptAt = null;
  }

  void retry() {
    status = TaskStatus.FAILED_RETRYABLE;
    long delay = (long) Math.pow(2, attempts);
    nextAttemptAt = OffsetDateTime.now().plus(Duration.ofSeconds(delay));
  }

  void failed() {
    status = TaskStatus.FAILED_NON_RETRYABLE;
    nextAttemptAt = null;
  }
}
