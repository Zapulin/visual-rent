package edu.uoc.epcsd.notification.domain.service;

import edu.uoc.epcsd.notification.application.kafka.ProductMessage;
import edu.uoc.epcsd.notification.application.rest.dto.NotificationDto;

import java.util.List;

public interface NotificationService {
    void notifyProductAvailable(ProductMessage productMessage);

    List<NotificationDto> getNotificationsForUser(Long userId);

    void deleteNotification(Long userId, Long notificationId);
}
