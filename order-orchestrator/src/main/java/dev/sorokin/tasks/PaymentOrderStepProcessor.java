package dev.sorokin.tasks;

interface PaymentOrderStepProcessor {

  Step step();

  void process(OrderPaymentContext context);

}
