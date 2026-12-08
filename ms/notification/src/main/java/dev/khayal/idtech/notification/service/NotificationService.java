package dev.khayal.idtech.notification.service;

import dev.khayal.idtech.notification.entity.NotificationEntity;
import dev.khayal.idtech.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {
	private final NotificationRepository notificationRepository;

	public void send(NotificationEntity notification) {
		notificationRepository.save(notification);
	}

	public List<NotificationEntity> forOrder(Long orderId) {
		return notificationRepository.findAllByOrderIdOrderByIdDesc(orderId);
	}
}
