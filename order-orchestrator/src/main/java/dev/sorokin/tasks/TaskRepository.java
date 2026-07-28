package dev.sorokin.tasks;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
interface TaskRepository extends JpaRepository<TaskEntity, Long> {

  @Query(value = """
        SELECT * FROM tasks
        WHERE status = 'NEW'
            OR (status = 'FAILED_RETRYABLE' AND next_attempt_at <= CURRENT_TIMESTAMP)
            OR (status = 'IN_PROGRESS' AND locked_until <= CURRENT_TIMESTAMP)
        ORDER BY created_at
        LIMIT :batchSize
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
  List<TaskEntity> pickTasks(@Param("batchSize") int batchSize);

  @Modifying
  @Query(value = """
        UPDATE tasks
        SET locked_until = CURRENT_TIMESTAMP + CAST(CONCAT(CAST(:seconds AS TEXT), 's') AS INTERVAL),
            attempts = attempts + 1,
            status = 'IN_PROGRESS',
            updated_at = CURRENT_TIMESTAMP
        WHERE id = :id
        """, nativeQuery = true)
  void lock(@Param("id") Long id, @Param("seconds") long seconds);

  @Modifying
  @Query(value = """
        UPDATE tasks
        SET status = 'FAILED_RETRYABLE',
            next_attempt_at = CURRENT_TIMESTAMP + CAST(CONCAT(CAST(POWER(2, attempts) AS TEXT), 's') AS INTERVAL),
            message = :message,
            locked_until = null,
            updated_at = CURRENT_TIMESTAMP
        WHERE id = :id AND status = 'IN_PROGRESS'
        """, nativeQuery = true)
  int scheduleRetry(@Param("id") Long id, @Param("message") String message);

  @Modifying
  @Query(value = """
        UPDATE TaskEntity t
        SET t.status = 'SUCCEEDED',
            t.step = 'PROCESSED',
            t.nextAttemptAt = null,
            t.lockedUntil = null,
            t.updatedAt = CURRENT_TIMESTAMP
        WHERE t.id = :id AND t.status = 'IN_PROGRESS'
        """)
  int complete(@Param("id") Long id);

  @Modifying
  @Query(value = """
        UPDATE TaskEntity t
        SET t.step = :step,
            t.updatedAt = CURRENT_TIMESTAMP
        WHERE t.id = :id AND t.status = 'IN_PROGRESS'
        """)
  int changeStep(@Param("id") Long id, @Param("step") Step step);

  @Modifying
  @Query(value = """
        UPDATE TaskEntity t
        SET t.status = 'FAILED_NON_RETRYABLE',
            t.nextAttemptAt = null,
            t.message = :message,
            t.lockedUntil = null,
            t.updatedAt = CURRENT_TIMESTAMP
        WHERE t.id = :id AND t.status = 'IN_PROGRESS'
        """)
  int failed(@Param("id") Long id, @Param("message") String message);

}
