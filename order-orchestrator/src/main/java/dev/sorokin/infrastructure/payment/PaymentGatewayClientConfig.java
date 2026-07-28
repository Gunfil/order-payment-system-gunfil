package dev.sorokin.infrastructure.payment;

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
@EnableConfigurationProperties(PaymentGatewayClientProperties.class)
class PaymentGatewayClientConfig {

  @Bean
  public PaymentGatewayClient paymentClient(
      RestClient.Builder builder,
      PaymentGatewayClientProperties props,
      ClientHttpRequestFactory paymentJdkRequestFactory
  ) {
    RestClient restClient = builder
        .baseUrl(props.getBaseUrl())
        .requestFactory(paymentJdkRequestFactory)
        .build();

    return HttpServiceProxyFactory
        .builderFor(RestClientAdapter.create(restClient))
        .build()
        .createClient(PaymentGatewayClient.class);
  }

  @Bean
  public ClientHttpRequestFactory paymentJdkRequestFactory(PaymentGatewayClientProperties properties) {
    HttpClient httpClient = HttpClient.newBuilder()
        .connectTimeout(properties.getConnectTimeout())
        .build();

    var requestFactory = new JdkClientHttpRequestFactory(httpClient);
    requestFactory.setReadTimeout(properties.getReadTimeout());

    return requestFactory;
  }

}
