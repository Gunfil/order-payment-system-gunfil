package dev.sorokin.domain.pay;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class OrderPaymentConfig {

  @Bean(destroyMethod = "shutdown")
  ExecutorService orderPaymentThreadPool(@Value("${payment.thread-pool-size}") int threadPoolSize) {
    return Executors.newFixedThreadPool(threadPoolSize);
  }

}
