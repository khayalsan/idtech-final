package dev.khayal.idtech.payment.event;

public record PaymentPaidEvent(Long paymentId, Long orderId) implements PaymentEvent {
    @Override
    public String topic() {
        return "payments.paid";
    }
}
