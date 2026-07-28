package dev.sorokin.infrastructure.warehouse;

import java.time.Duration;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "warehouse")
class WarehouseClientProperties {

  private String baseUrl;
  private Duration connectTimeout;
  private Duration readTimeout;

}
