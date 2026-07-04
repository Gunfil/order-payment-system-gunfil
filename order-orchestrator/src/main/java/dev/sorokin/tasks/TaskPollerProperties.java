package dev.sorokin.tasks;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "task-processor.poller")
class TaskPollerProperties {

  private int batchSize;
  private Duration processingTimeOffset;

  int getBatchSize() {
    return batchSize;
  }

  Duration getProcessingTimeOffset() {
    return processingTimeOffset;
  }

  void setBatchSize(int batchSize) {
    this.batchSize = batchSize;
  }

  void setProcessingTimeOffset(Duration processingTimeOffset) {
    this.processingTimeOffset = processingTimeOffset;
  }
}
