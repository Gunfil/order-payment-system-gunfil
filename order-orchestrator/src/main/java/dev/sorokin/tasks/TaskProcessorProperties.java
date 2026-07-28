package dev.sorokin.tasks;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "task-processor")
class TaskProcessorProperties {

  private int threadPoolSize;
  private int maxAttempts;

}
