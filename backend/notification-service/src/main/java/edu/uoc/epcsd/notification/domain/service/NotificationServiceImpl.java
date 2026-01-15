package edu.uoc.epcsd.notification.domain.service;

import edu.uoc.epcsd.notification.application.kafka.ProductMessage;
import edu.uoc.epcsd.notification.application.rest.dtos.GetProductResponse;
import edu.uoc.epcsd.notification.application.rest.dtos.GetUserResponse;
import edu.uoc.epcsd.notification.application.rest.dto.NotificationDto;
import edu.uoc.epcsd.notification.domain.model.NotificationEntity;
import edu.uoc.epcsd.notification.domain.repository.NotificationRepository;
import org.springframework.http.ResponseEntity;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Log4j2
@Service
public class NotificationServiceImpl implements NotificationService {

    @Value("${userService.getUsersToAlert.url:}")
    private String userServiceUrl;

    @Value("${productService.getProductDetails.url:}")
    private String productServiceUrl;

    private final NotificationRepository notificationRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void notifyProductAvailable(ProductMessage productMessage) {
        if (productServiceUrl == null || productServiceUrl.trim().isEmpty() ||
                userServiceUrl == null || userServiceUrl.trim().isEmpty()) {
            log.warn("ProductService or UserService URL not configured - skipping notifyProductAvailable");
            return;
        }

        log.info("Processing product availability notification for productId: " + productMessage.getProductId());

        RestTemplate restTemplate = new RestTemplate();
        GetProductResponse product = null;
        GetUserResponse[] usersToAlert = null;

        // Get product details
        try {
            ResponseEntity<GetProductResponse> productResponse = restTemplate.getForEntity(
                    productServiceUrl,
                    GetProductResponse.class,
                    productMessage.getProductId()
            );
            product = productResponse.getBody();
            log.info("Retrieved product details: " + (product != null ? product.getName() : "null"));
        } catch (Exception e) {
            log.error("Failed to get product details for productId " + productMessage.getProductId(), e);
        }

        // Get users to alert
        try {
            ResponseEntity<GetUserResponse[]> usersResponse = restTemplate.getForEntity(
                    userServiceUrl,
                    GetUserResponse[].class,
                    productMessage.getProductId(),
                    java.time.LocalDate.now()
            );
            usersToAlert = usersResponse.getBody();
            log.info("Retrieved " + (usersToAlert != null ? usersToAlert.length : 0) + " users to alert");
        } catch (Exception e) {
            log.error("Failed to get users to alert for productId " + productMessage.getProductId(), e);
        }

        if (usersToAlert == null || usersToAlert.length == 0) {
            log.warn("No users to alert for productId " + productMessage.getProductId());
            return;
        }

        for (GetUserResponse user : usersToAlert) {
            String msg = "New units available on product \"" + (product != null ? product.getName() : "(unknown)") + "\".";
            log.info("Creating notification for user " + user.getFullName() + " at \"" + user.getEmail() + "\"");

            NotificationEntity entityToSave = new NotificationEntity(user.getId(), msg, "PRODUCT_AVAILABILITY");
            notificationRepository.save(entityToSave);
            log.info("Notification saved with ID: " + entityToSave.getId());
        }
    }

    @Override
    public List<NotificationDto> getNotificationsForUser(Long userId) {
        List<NotificationEntity> list = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return list.stream()
                .map(n -> new NotificationDto(n.getId(), n.getMessage(), n.getType(), n.isRead(), n.getCreatedAt()))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteNotification(Long userId, Long notificationId) {
        notificationRepository.findById(notificationId)
                .filter(n -> n.getUserId().equals(userId))
                .ifPresent(notificationRepository::delete);
    }
}
