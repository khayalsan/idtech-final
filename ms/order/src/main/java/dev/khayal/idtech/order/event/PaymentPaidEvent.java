package dev.khayal.idtech.order.event;

public record PaymentPaidEvent(Long paymentId, Long orderId) {
}
