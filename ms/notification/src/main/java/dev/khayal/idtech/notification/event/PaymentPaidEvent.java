package dev.khayal.idtech.notification.event;

public record PaymentPaidEvent(
		Long paymentId,
		Long orderId
) implements Event {
}
