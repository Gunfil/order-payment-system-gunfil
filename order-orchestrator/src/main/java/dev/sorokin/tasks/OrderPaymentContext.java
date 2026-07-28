package dev.sorokin.tasks;

import dev.sorokin.domain.OrderEntity;

class OrderPaymentContext {

  private final OrderEntity order;
  private Step step;

  OrderPaymentContext(OrderEntity order, Step step) {
    this.order = order;
    this.step = step;
  }

  OrderEntity getOrder() {
    return order;
  }

  void setStep(Step step) {
    this.step = step;
  }

  Step getStep() {
    return step;
  }
}
