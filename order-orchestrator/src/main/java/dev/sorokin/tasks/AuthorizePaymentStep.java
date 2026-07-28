package dev.sorokin.tasks;

import dev.sorokin.api.payment.AuthorizationStatus;
import dev.sorokin.api.payment.AuthorizePaymentRequestDto;
import dev.sorokin.api.payment.AuthorizePaymentResponseDto;
import dev.sorokin.domain.OrderEntity;
import dev.sorokin.infrastructure.payment.PaymentGatewayClient;
import dev.sorokin.tasks.PaymentOrderException.AuthorizationDeclinedError;
import dev.sorokin.tasks.PaymentOrderException.ExternalServerError;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

@Slf4j
@Component
@RequiredArgsConstructor
class AuthorizePaymentStep implements PaymentOrderStepProcessor {

  private final PaymentGatewayClient paymentClient;

  @Override
  public Step step() {
    return Step.AUTH;
  }

  @Override
  public void process(OrderPaymentContext context) {
    OrderEntity order = context.getOrder();
    AuthorizePaymentResponseDto authorizePaymentRs = authorizePayment(
        order.getCustomerId(), order.getClientEstimate(), order.getId()
    );

    if (AuthorizationStatus.DECLINED == authorizePaymentRs.status()) {
      log.info("Авторизация платежа отклонена: orderId={}, reason={}",
          order.getId(), authorizePaymentRs.message());
      order.nonAuthorized(authorizePaymentRs.message());
      throw new AuthorizationDeclinedError();
    }
    log.info("Авторизация платежа прошла успешно: orderId={}", order.getId());
    order.authorized(authorizePaymentRs.authorizedAmount());
    context.setStep(Step.REPRICE);
  }

  private AuthorizePaymentResponseDto authorizePayment(long customerId, BigDecimal amount, UUID orderId) {
    var authorizePaymentRq = new AuthorizePaymentRequestDto(orderId, customerId, amount);
    try {
      return paymentClient.authorizePayment(authorizePaymentRq);
    } catch (HttpServerErrorException | ResourceAccessException e) {
      log.error("Ошибка во время авторизации платежа заказа: orderId={}", orderId, e);
      throw new ExternalServerError(e.getMessage());
    } catch (Exception e) {
      log.error(e.getMessage(), e);
      throw new RuntimeException(e.getMessage());
    }
  }
}
