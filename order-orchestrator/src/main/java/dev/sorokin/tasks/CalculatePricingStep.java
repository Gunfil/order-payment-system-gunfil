package dev.sorokin.tasks;

import dev.sorokin.api.warehouse.CalculatePricingRequestDto;
import dev.sorokin.api.warehouse.CalculatePricingResponseDto;
import dev.sorokin.domain.OrderEntity;
import dev.sorokin.infrastructure.warehouse.WarehouseClient;
import dev.sorokin.tasks.PaymentOrderException.AmountChangedError;
import dev.sorokin.tasks.PaymentOrderException.EmptyFinalAmountError;
import dev.sorokin.tasks.PaymentOrderException.ExternalServerError;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

@Slf4j
@Component
@RequiredArgsConstructor
class CalculatePricingStep implements PaymentOrderStepProcessor {

  private static final String AMOUNT_ERROR_MESSAGE = "Итоговая стоимость заказа увеличилась c %s до %s";

  private final WarehouseClient warehouseClient;

  @Override
  public Step step() {
    return Step.REPRICE;
  }

  @Override
  public void process(OrderPaymentContext context) {
    OrderEntity order = context.getOrder();
    CalculatePricingResponseDto calculatePricingRs = calculatePricing(order.getId());
    if (calculatePricingRs.finalAmount() == null) {
      log.error("Warehouse вернул null. orderId: {}", order.getId());
      order.repricingFailed("Не удалось проверить сумму заказа");
      throw new EmptyFinalAmountError();
    }

    order.setFinalAmount(calculatePricingRs.finalAmount());
    if (order.getFinalAmount().compareTo(order.getAuthorizedAmount()) > 0) {
      log.info("Итоговая стоимость заказа {} увеличилась c {} до {}, reason={}",
          order.getId(), order.getAuthorizedAmount(), order.getFinalAmount(), calculatePricingRs.reason());
      order.repricingFailed(AMOUNT_ERROR_MESSAGE.formatted(order.getAuthorizedAmount(), order.getFinalAmount()));
      throw new AmountChangedError();
    }
    context.setStep(Step.CAPTURE);
    log.info("Перерасчет стоимости выполнен: orderId={}", order.getId());
  }

  private CalculatePricingResponseDto calculatePricing(UUID orderId) {
    CalculatePricingRequestDto repriceRq = new CalculatePricingRequestDto(orderId);
    try {
      return warehouseClient.calculatePricing(repriceRq);
    } catch (HttpServerErrorException | ResourceAccessException e) {
      log.error("Ошибка во время расчета суммы заказа: orderId={}", orderId, e);
      throw new ExternalServerError(e.getMessage());
    } catch (Exception e) {
      log.error(e.getMessage(), e);
      throw new RuntimeException(e.getMessage());
    }
  }
}
