package dev.khayal.idtech.order.dto;

import dev.khayal.idtech.order.entity.OrderEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import jakarta.validation.Valid;

import java.util.List;

/**
 * DTO for {@link OrderEntity}
 */
public record OrderDto(
    @Size(min = 2, max = 100) @NotBlank String pickupAddress,
    @Size(min = 2, max = 100) @NotBlank String deliveryAddress,
    @NotEmpty List<@Valid OrderItemDto> items
) { }
