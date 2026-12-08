package dev.khayal.idtech.notification.controller;

import dev.khayal.idtech.notification.entity.NotificationEntity;
import dev.khayal.idtech.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {
	private final NotificationService notificationService;

	@GetMapping("/orders/{orderId}")
	public List<NotificationEntity> forOrder(@PathVariable Long orderId) {
		return notificationService.forOrder(orderId);
	}
}
