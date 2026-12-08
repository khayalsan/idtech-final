package dev.khayal.idtech.notification.event;

public record OrderRejectedEvent(Long orderId) implements Event {
}
