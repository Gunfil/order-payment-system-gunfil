package dev.sorokin.infrastructure.payment;

import dev.sorokin.api.payment.AuthorizePaymentRequestDto;
import dev.sorokin.api.payment.AuthorizePaymentResponseDto;
import dev.sorokin.api.payment.CapturePaymentRequestDto;
import dev.sorokin.api.payment.CapturePaymentResponseDto;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange(accept = "application/json", contentType = "application/json")
public interface PaymentGatewayClient {

  @PostExchange("/payment/authorize")
  AuthorizePaymentResponseDto authorizePayment(@RequestBody AuthorizePaymentRequestDto authorizePaymentRequest);

  @PostExchange("/payment/capture")
  CapturePaymentResponseDto capturePayment(@RequestBody CapturePaymentRequestDto capturePaymentRequest);

}
