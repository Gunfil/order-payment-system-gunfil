package dev.sorokin.infrastructure.payment;

import java.time.Duration;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "payment")
class PaymentGatewayClientProperties {

  private String baseUrl;
  private Duration connectTimeout;
  private Duration readTimeout;

}
