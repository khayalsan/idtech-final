package dev.khayal.idtech.payment.service;

import dev.khayal.idtech.payment.entity.PaymentEntity;
import dev.khayal.idtech.payment.entity.CourierBalanceEntity;
import dev.khayal.idtech.payment.event.OrderCreatedEvent;
import dev.khayal.idtech.payment.event.OrderDeliveredEvent;
import dev.khayal.idtech.payment.event.PaymentPaidEvent;
import dev.khayal.idtech.payment.event.PaymentPendingEvent;
import dev.khayal.idtech.payment.repository.CourierBalanceRepository;
import dev.khayal.idtech.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static dev.khayal.idtech.payment.enums.PaymentStatus.*;

@Service
@RequiredArgsConstructor
public class PaymentService {
	private final PaymentRepository paymentRepository;
	private final PaymentEventProducer paymentEventProducer;
	private final CourierBalanceRepository courierBalanceRepository;

	public BigDecimal viewTotalEarnings(Long courierId) {
		return courierBalanceRepository.findByCourierId(courierId)
			.map(CourierBalanceEntity::getTurnover).orElse(BigDecimal.ZERO);
	}

	public BigDecimal viewCurrentBalance(Long courierId) {
		return courierBalanceRepository.findByCourierId(courierId)
			.map(CourierBalanceEntity::getAmount).orElse(BigDecimal.ZERO);
	}

	@Transactional
	public void payCourier(OrderDeliveredEvent event) {
		var payment = findPayment(event.orderId());
		if (payment.getStatus() == COMPLETED) return;
		if (payment.getStatus() != PAID || event.courierId() == null) {
			throw new IllegalStateException("Order payment must be paid before delivery earnings are recorded");
		}
		var earning = calculateCourierEarning(payment.getAmount());
		var balance = courierBalanceRepository.findByCourierId(event.courierId())
			.orElseGet(() -> {
				var newBalance = new CourierBalanceEntity();
				newBalance.setCourierId(event.courierId());
				newBalance.setAmount(BigDecimal.ZERO);
				newBalance.setTurnover(BigDecimal.ZERO);
				return newBalance;
			});
		balance.setAmount(balance.getAmount().add(earning));
		balance.setTurnover(balance.getTurnover().add(earning));
		payment.setCourierId(event.courierId());
		payment.setStatus(COMPLETED);
		courierBalanceRepository.save(balance);
		paymentRepository.save(payment);
	}

	private BigDecimal calculateCourierEarning(BigDecimal orderPrice) {
		return orderPrice.multiply(new BigDecimal("0.20")).setScale(2, RoundingMode.HALF_UP);
	}

	public void createPayment(OrderCreatedEvent event) {
		if (paymentRepository.findByOrderId(event.orderId()).isPresent()) return;
		var payment = new PaymentEntity();
		payment.setOrderId(event.orderId());
		payment.setAmount(event.price());
		payment.setStatus(PENDING);
		paymentRepository.save(payment);
		paymentEventProducer.publish(new PaymentPendingEvent(payment.getId(), event.orderId()));
	}

	public void finishPayment(Long orderId) {
		var payment = findPayment(orderId);
		if (payment.getStatus() != PENDING) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment is already paid");
		}
		payment.setStatus(PAID);
		paymentRepository.save(payment);
		paymentEventProducer.publish(new PaymentPaidEvent(payment.getId(), orderId));
	}

	public void rejectPayment(Long orderId) {
		var payment = findPayment(orderId);
		if (payment.getStatus() == REFUNDED) return;
		if (payment.getStatus() != PAID) {
			throw new IllegalStateException("Only a paid order can be rejected after courier lookup");
		}
		payment.setStatus(REFUNDED);
		paymentRepository.save(payment);
	}

	public List<PaymentEntity> viewPaymentHistory(Long courierId) {
		return paymentRepository.findAllByCourierIdOrderByIdDesc(courierId);
	}

	public PaymentEntity forOrder(Long orderId) {
		return findPayment(orderId);
	}

	private PaymentEntity findPayment(Long orderId) {
		return paymentRepository.findByOrderId(orderId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
	}
}
