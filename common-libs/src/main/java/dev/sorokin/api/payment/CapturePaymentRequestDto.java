package dev.sorokin.api.payment;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Запрос на списание (capture) по ранее авторизованной карте
 */
public record CapturePaymentRequestDto(
        UUID orderId,
        BigDecimal captureAmount,
        Long customerId
) {}
