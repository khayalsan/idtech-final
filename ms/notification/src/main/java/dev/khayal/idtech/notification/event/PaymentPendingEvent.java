package dev.khayal.idtech.notification.event;

public record PaymentPendingEvent(
		Long paymentId,
		Long orderId
) implements Event {
}
