package dev.khayal.idtech.payment.event;

import java.math.BigDecimal;

public record OrderCreatedEvent(Long orderId, BigDecimal price) {
}
