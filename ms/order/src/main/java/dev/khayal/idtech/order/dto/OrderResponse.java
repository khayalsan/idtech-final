package dev.khayal.idtech.order.dto;

import dev.khayal.idtech.order.entity.OrderEntity;
import dev.khayal.idtech.order.enums.OrderStatus;

import java.math.BigDecimal;

public record OrderResponse(
    Long id,
    String pickupAddress,
    String deliveryAddress,
    Long courierId,
    OrderStatus status,
    BigDecimal price
) {
    public static OrderResponse from(OrderEntity order) {
        return new OrderResponse(order.getId(), order.getPickupAddress(),
            order.getDeliveryAddress(), order.getCourierId(), order.getStatus(), order.getPrice());
    }
}
