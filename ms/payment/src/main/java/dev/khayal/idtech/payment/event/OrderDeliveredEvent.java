package dev.khayal.idtech.payment.event;

public record OrderDeliveredEvent(Long orderId, Long courierId) {
}
