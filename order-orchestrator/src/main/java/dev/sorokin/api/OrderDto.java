package dev.sorokin.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.sorokin.domain.PaymentStatus;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Builder;

@Builder
public record OrderDto(
        UUID id,
        String address,
        BigDecimal clientEstimate,
        BigDecimal authorizedAmount,
        BigDecimal finalAmount,
        BigDecimal capturedAmount,
        PaymentStatus paymentStatus,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        String failureReason
) { }
