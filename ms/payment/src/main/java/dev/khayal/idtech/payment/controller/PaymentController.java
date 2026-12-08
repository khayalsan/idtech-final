package dev.khayal.idtech.payment.controller;

import dev.khayal.idtech.payment.entity.PaymentEntity;
import dev.khayal.idtech.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {
	private final PaymentService paymentService;

	@PostMapping("/orders/{orderId}/pay")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void payOrder(@PathVariable Long orderId) {
		paymentService.finishPayment(orderId);
	}

	@GetMapping("/orders/{orderId}")
	public PaymentEntity forOrder(@PathVariable Long orderId) {
		return paymentService.forOrder(orderId);
	}

	@GetMapping("/couriers/{courierId}/balance")
	public BigDecimal balance(@PathVariable Long courierId) {
		return paymentService.viewCurrentBalance(courierId);
	}

	@GetMapping("/couriers/{courierId}/turnover")
	public BigDecimal turnover(@PathVariable Long courierId) {
		return paymentService.viewTotalEarnings(courierId);
	}

	@GetMapping("/couriers/{courierId}/history")
	public List<PaymentEntity> history(@PathVariable Long courierId) {
		return paymentService.viewPaymentHistory(courierId);
	}
}
