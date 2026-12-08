package dev.khayal.idtech.order.mapper;

import dev.khayal.idtech.order.dto.OrderDto;
import dev.khayal.idtech.order.dto.OrderItemDto;
import dev.khayal.idtech.order.entity.OrderEntity;
import dev.khayal.idtech.order.entity.OrderItemEntity;
import dev.khayal.idtech.order.event.OrderCreatedEvent;
import dev.khayal.idtech.order.event.OrderDeliveredEvent;
import dev.khayal.idtech.order.event.OrderPickedUpEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderEntity toEntity(OrderDto orderDto);
    OrderItemEntity toEntity(OrderItemDto orderItemDto);
    OrderDto toDto(OrderEntity orderEntity);

    @Mapping(source = "id", target = "orderId")
    OrderCreatedEvent toCreatedEvent(OrderEntity orderEntity);
    @Mapping(source = "id", target = "orderId")
    OrderPickedUpEvent toPickedUpEvent(OrderEntity orderEntity);

    @Mapping(source = "id", target = "orderId")
    OrderDeliveredEvent toDeliveredEvent(OrderEntity orderEntity);

}

