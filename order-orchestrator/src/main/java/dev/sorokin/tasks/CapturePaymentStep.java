package dev.sorokin.tasks;

import dev.sorokin.api.payment.CapturePaymentRequestDto;
import dev.sorokin.api.payment.CapturePaymentResponseDto;
import dev.sorokin.api.payment.CaptureStatus;
import dev.sorokin.domain.OrderEntity;
import dev.sorokin.infrastructure.payment.PaymentGatewayClient;
import dev.sorokin.tasks.PaymentOrderException.CapturePaymentError;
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
class CapturePaymentStep implements PaymentOrderStepProcessor {

  private final PaymentGatewayClient paymentClient;

  @Override
  public Step step() {
    return Step.CAPTURE;
  }

  @Override
  public void process(OrderPaymentContext context) {
    OrderEntity order = context.getOrder();
    CapturePaymentResponseDto capturePaymentRs = capture(order.getFinalAmount(), order.getCustomerId(), order.getId());
    if (capturePaymentRs.status() == CaptureStatus.FAILED) {
      log.info("Не удалось оплатить заказ: orderId={}, reason={}",
          order.getId(), capturePaymentRs.message());
      order.captureFailed(capturePaymentRs.message());
      throw new CapturePaymentError();
    }
    log.info("Заказ оплачен: orderId={}", order.getId());

    order.paid(capturePaymentRs.capturedAmount());
    context.setStep(Step.PROCESSED);
  }

  private CapturePaymentResponseDto capture(BigDecimal finalAmount, long customerId, UUID orderId) {
    CapturePaymentRequestDto captureRq = new CapturePaymentRequestDto(orderId, finalAmount, customerId);
    try {
      return paymentClient.capturePayment(captureRq);
    } catch (HttpServerErrorException | ResourceAccessException e) {
      log.error("Ошибка во время оплаты заказа: orderId={}", orderId, e);
      throw new ExternalServerError(e.getMessage());
    } catch (Exception e) {
      log.error(e.getMessage(), e);
      throw new RuntimeException(e.getMessage());
    }
  }
}
