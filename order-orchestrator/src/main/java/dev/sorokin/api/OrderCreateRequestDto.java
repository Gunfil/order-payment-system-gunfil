package dev.sorokin.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record OrderCreateRequestDto(
        @NotNull
        String address,

        @NotNull
        Long customerId,

        @NotNull
        @Positive
        BigDecimal amount
) {

}
