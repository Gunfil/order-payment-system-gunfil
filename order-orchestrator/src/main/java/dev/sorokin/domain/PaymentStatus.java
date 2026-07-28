package dev.sorokin.domain;

public enum PaymentStatus {

  NEW,
  AUTHORIZED,
  AUTHORIZATION_FAILED,
  PRICE_CHANGED_FAILED,
  CAPTURE_FAILED,
  SUCCEED_PAID
}
