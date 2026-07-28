package dev.sorokin.infrastructure.warehouse;

import java.net.http.HttpClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
@EnableConfigurationProperties(WarehouseClientProperties.class)
class WarehouseClientConfig {

  @Bean
  public WarehouseClient warehouseClient(
      RestClient.Builder builder,
      WarehouseClientProperties props,
      ClientHttpRequestFactory warehouseJdkRequestFactory
  ) {
    RestClient restClient = builder
        .baseUrl(props.getBaseUrl())
        .requestFactory(warehouseJdkRequestFactory)
        .build();

    return HttpServiceProxyFactory
        .builderFor(RestClientAdapter.create(restClient))
        .build()
        .createClient(WarehouseClient.class);
  }

  @Bean
  public ClientHttpRequestFactory warehouseJdkRequestFactory(WarehouseClientProperties properties) {
    HttpClient httpClient = HttpClient.newBuilder()
        .connectTimeout(properties.getConnectTimeout())
        .build();

    var requestFactory = new JdkClientHttpRequestFactory(httpClient);
    requestFactory.setReadTimeout(properties.getReadTimeout());

    return requestFactory;
  }
}
