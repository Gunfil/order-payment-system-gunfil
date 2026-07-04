package dev.sorokin.domain.pay;

import dev.sorokin.api.payment.AuthorizationStatus;
import dev.sorokin.api.payment.AuthorizePaymentRequestDto;
import dev.sorokin.api.payment.AuthorizePaymentResponseDto;
import dev.sorokin.api.payment.CapturePaymentRequestDto;
import dev.sorokin.api.payment.CapturePaymentResponseDto;
import dev.sorokin.api.payment.CaptureStatus;
import dev.sorokin.api.warehouse.CalculatePricingRequestDto;
import dev.sorokin.api.warehouse.CalculatePricingResponseDto;
import dev.sorokin.domain.OrderEntity;
import dev.sorokin.domain.OrderJpaRepository;
import dev.sorokin.domain.PaymentStatus;
import dev.sorokin.infrastructure.StubHttpClient;
import dev.sorokin.tasks.ProcessingResult;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderProcessor {

  private static final String REPRICE_ERROR_MESSAGE = "Итоговая стоимость заказа изменилась c %s до %s";

  private final OrderJpaRepository orderRepository;
  private final StubHttpClient stubHttpClient;
  private final ExecutorService orderPaymentThreadPool;

  public ProcessingResult process(UUID orderId) {
    Optional<OrderEntity> orderEntity = orderRepository.findById(orderId);
    if (orderEntity.isEmpty()) {
      log.error("Заказ не найден: id={}", orderId);
      return ProcessingResult.NON_RETRYABLE_ERROR;
    }

    var order = orderEntity.get();

    Callable<ProcessingResult> orderProcessing = getOrderProcessing(order);
    Future<ProcessingResult> result = orderPaymentThreadPool.submit(orderProcessing);

    try {
      return result.get();
    } catch (InterruptedException e) {
      log.error("Поток прерван: id={}", orderId);
      Thread.currentThread().interrupt();
      return ProcessingResult.RETRYABLE_ERROR;
    } catch (ExecutionException e) {
      log.error("Ошибка во время обработки заказа: orderId={}", orderId, e);
      return ProcessingResult.RETRYABLE_ERROR;
    }
  }

  private Callable<ProcessingResult> getOrderProcessing(OrderEntity order) {
    return () -> {
      AuthorizePaymentResponseDto authorizePaymentRs = authorizePayment(order.getCustomerId(), order.getClientEstimate());
      if (AuthorizationStatus.DECLINED == authorizePaymentRs.status()) {
        log.info("Авторизация платежа отклонена: orderId={}, reason={}",
            order.getId(), authorizePaymentRs.message());
        order.nonAuthorized(authorizePaymentRs.message());
        orderRepository.save(order);
        return ProcessingResult.NON_RETRYABLE_ERROR;
      }
      log.info("Авторизация платежа прошла успешно: orderId={}", order.getId());
      order.setAuthorizedAmount(authorizePaymentRs.authorizedAmount());

      CalculatePricingResponseDto calculatePricingRs = calculatePricing(order.getId());
      order.setFinalAmount(calculatePricingRs.finalAmount());
      if (order.getFinalAmount().compareTo(order.getAuthorizedAmount()) > 0) {
        log.info("Итоговая стоимость заказа {} изменилась c {} до {}, reason={}",
            order.getId(), order.getAuthorizedAmount(), order.getFinalAmount(), calculatePricingRs.reason());
        order.repricingFailed(REPRICE_ERROR_MESSAGE.formatted(order.getAuthorizedAmount(), order.getFinalAmount()));
        orderRepository.save(order);
        return ProcessingResult.NON_RETRYABLE_ERROR;
      }
      log.info("Перерасчет стоимости выполнен: orderId={}", order.getId());

      CapturePaymentResponseDto capturePaymentRs = capture(order.getFinalAmount(), order.getCustomerId());
      if (capturePaymentRs.status() == CaptureStatus.FAILED) {
        log.info("Не удалось оплатить заказ: orderId={}, reason={}",
            order.getId(), capturePaymentRs.message());
        order.captureFailed(capturePaymentRs.message());
        orderRepository.save(order);
        return ProcessingResult.NON_RETRYABLE_ERROR;
      }
      log.info("Заказ оплачен: orderId={}", order.getId());

      order.setCapturedAmount(capturePaymentRs.capturedAmount());
      order.setPaymentStatus(PaymentStatus.SUCCEED_PAID);
      orderRepository.save(order);

      return ProcessingResult.SUCCESS;
    };
  }

  private AuthorizePaymentResponseDto authorizePayment(long customerId, BigDecimal amount) {
    var authorizePaymentRq = new AuthorizePaymentRequestDto(customerId, amount);
    return stubHttpClient.authorizePayment(authorizePaymentRq);
  }

  private CalculatePricingResponseDto calculatePricing(UUID orderId) {
    CalculatePricingRequestDto repriceRq = new CalculatePricingRequestDto(orderId);
    return stubHttpClient.calculatePricing(repriceRq);
  }

  private CapturePaymentResponseDto capture(BigDecimal finalAmount, long customerId) {
    CapturePaymentRequestDto captureRq = new CapturePaymentRequestDto(finalAmount, customerId);
    return stubHttpClient.capturePayment(captureRq);
  }

}
