package dev.sorokin.tasks;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "task-processor.poller")
class TaskPollerProperties {

  private int batchSize;
  private Duration lockDuration;

  int getBatchSize() {
    return batchSize;
  }

  Duration getLockDuration() {
    return lockDuration;
  }

  void setBatchSize(int batchSize) {
    this.batchSize = batchSize;
  }

  void setLockDuration(Duration lockDuration) {
    this.lockDuration = lockDuration;
  }
}
