package dev.sorokin.tasks;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
interface TaskRepository extends JpaRepository<TaskEntity, Long> {

  @Query(value = """
  SELECT * FROM tasks
    WHERE status = 'NEW'
        OR (status = 'FAILED_RETRYABLE' AND next_attempt_at <= current_timestamp)
        OR (status = 'IN_PROGRESS' AND next_attempt_at <= current_timestamp)
    ORDER BY id
    LIMIT :batchSize
    FOR UPDATE SKIP LOCKED
  """, nativeQuery = true)
  List<TaskEntity> pickTasks(@Param("batchSize") int batchSize);

}
