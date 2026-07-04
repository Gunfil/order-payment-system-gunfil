package dev.sorokin.tasks;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class TaskDispatcherConfig {

  @Bean(destroyMethod = "shutdown")
  ExecutorService taskDispatcherThreadPool(@Value("${task-processor.thread-pool-size}") int threadPoolSize) {
    return Executors.newFixedThreadPool(threadPoolSize);
  }

}
