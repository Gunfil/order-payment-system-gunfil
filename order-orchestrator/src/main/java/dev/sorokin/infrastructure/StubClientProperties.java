package dev.sorokin.infrastructure;

import java.time.Duration;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "payment")
public class StubClientProperties {

  private String stubUrl;
  private Duration connectTimeout;
  private Duration readTimeout;

}
