package dev.sorokin.api;

import java.math.BigDecimal;

public record OrderCreateRequestDto(
        String address,
        Long customerId,
        BigDecimal amount
) {

  public OrderCreateRequestDto {
    if (customerId == null) {
      throw new IllegalArgumentException("Не заполнен customerId");
    }
    if (amount == null) {
      throw new IllegalArgumentException("Не заполнен amount");
    }
  }
}
