package dev.sorokin.tasks;

abstract class PaymentOrderException extends RuntimeException {

  private PaymentOrderException(String message) {
    super(message);
  }

  static class ExternalServerError extends PaymentOrderException {

    ExternalServerError(String message) {
      super(message);
    }
  }

  static class AuthorizationDeclinedError extends PaymentOrderException {

    private static final String MESSAGE = "Авторизация отклонена";

    AuthorizationDeclinedError() {
      super(MESSAGE);
    }
  }

  static class AmountChangedError extends PaymentOrderException {

    private static final String MESSAGE = "Увеличилась стоимость заказа";

    AmountChangedError() {
      super(MESSAGE);
    }
  }

  static class EmptyFinalAmountError extends PaymentOrderException {

    private static final String MESSAGE = "Не удалось проверить сумму заказа";

    EmptyFinalAmountError() {
      super(MESSAGE);
    }
  }

  static class CapturePaymentError extends PaymentOrderException {

    private static final String MESSAGE = "Не удалось оплатить заказ";

    CapturePaymentError() {
      super(MESSAGE);
    }
  }

  static class ConcurrentProcessingError extends PaymentOrderException {

    private static final String MESSAGE = "Другой поток изменил задачу. taskId = %s";

    ConcurrentProcessingError(long taskId) {
      super(MESSAGE.formatted(taskId));
    }
  }
}
