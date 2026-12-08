package dev.khayal.idtech.payment.service;

import dev.khayal.idtech.payment.event.OrderCreatedEvent;
import dev.khayal.idtech.payment.event.OrderDeliveredEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderEventListener {
	private final PaymentService paymentService;

	@KafkaListener(
			topics = "orders.created",
			groupId = "ms-payment"
	)
	public void onOrderCreated(OrderCreatedEvent event) {
		paymentService.createPayment(event);
	}

	@KafkaListener(
			topics = "orders.delivered",
			groupId = "ms-payment"
	)
	public void onOrderDelivered(OrderDeliveredEvent event) {
		paymentService.payCourier(event);
	}
}
