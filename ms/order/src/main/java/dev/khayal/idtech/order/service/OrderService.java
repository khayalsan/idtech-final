package dev.khayal.idtech.order.service;

import dev.khayal.idtech.order.exception.OrderNotFoundException;
import dev.khayal.idtech.order.exception.CourierNotFoundException;
import dev.khayal.idtech.order.dto.OrderDto;
import dev.khayal.idtech.order.entity.OrderEntity;
import dev.khayal.idtech.order.feign.CourierClient;
import dev.khayal.idtech.order.event.OrderRejectedEvent;
import dev.khayal.idtech.order.mapper.OrderMapper;
import dev.khayal.idtech.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;

import static dev.khayal.idtech.order.enums.OrderStatus.*;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OrderEventProducer eventProducer;
    private final CourierClient courierClient;

    public OrderEntity createOrder(OrderDto orderDto) {
        var price = calculatePrice(orderDto);
        var deliveryFee = calculateDeliveryFee(orderDto);
        var orderEntity = orderMapper.toEntity(orderDto);
        orderEntity.setStatus(CREATED);
        orderEntity.setPrice(price.add(deliveryFee));
        
        orderRepository.save(orderEntity);
        eventProducer.publish(orderMapper.toCreatedEvent(orderEntity));
        return orderEntity;
    }

    public OrderEntity getOrder(Long orderId) {
        return orderRepository.findById(orderId).orElseThrow(OrderNotFoundException::new);
    }
    public void finishOrder(Long orderId) {
        OrderEntity orderEntity = orderRepository.findById(orderId).orElseThrow(OrderNotFoundException::new);
        if (orderEntity.getStatus() != CREATED) {
            return;
        }
        Long courierId;
        try {
            courierId = courierClient.getAvailable();
        } catch (CourierNotFoundException ex) {
            courierId = null;
        }
        if (courierId == null) {
            orderEntity.setStatus(REJECTED);
        } else {
            orderEntity.setStatus(PICKED_UP);
            orderEntity.setCourierId(courierId);
        }
        orderRepository.save(orderEntity);
        if (courierId == null) {
            eventProducer.publish(new OrderRejectedEvent(orderEntity.getId()));
        } else {
            eventProducer.publish(orderMapper.toPickedUpEvent(orderEntity));
        }
    }

    public void orderDelivered(Long orderId) {
        OrderEntity orderEntity = orderRepository.findById(orderId).orElseThrow(OrderNotFoundException::new);
        if (orderEntity.getStatus() != PICKED_UP) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order must be picked up before delivery");
        }
        orderEntity.setStatus(DELIVERED);
        orderRepository.save(orderEntity);
        eventProducer.publish(orderMapper.toDeliveredEvent(orderEntity));
    }

    private BigDecimal calculatePrice(OrderDto orderDto) {
        // TODO: get item price
        BigDecimal itemPrice = new BigDecimal(1);
        return orderDto.items().stream()
            .map(item -> itemPrice.multiply(new BigDecimal(item.quantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateDeliveryFee(OrderDto orderDto) {
        // TODO: calculate fee per item
        BigDecimal itemFee = new BigDecimal("0.1");
        return orderDto.items().stream()
            .map(item -> itemFee.multiply(new BigDecimal(item.quantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
