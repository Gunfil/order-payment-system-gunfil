package dev.sorokin.infrastructure.warehouse;

import dev.sorokin.api.warehouse.CalculatePricingRequestDto;
import dev.sorokin.api.warehouse.CalculatePricingResponseDto;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange(accept = "application/json", contentType = "application/json")
public interface WarehouseClient {

  @PostExchange("/warehouse/calculate-price")
  CalculatePricingResponseDto calculatePricing(@RequestBody CalculatePricingRequestDto calculatePricingRequest);
}
