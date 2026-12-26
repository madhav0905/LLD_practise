package com.example.notification.service;
import com.example.notification.model.*;
import com.example.notification.repository.InMemoryDeliveryRepository;
import com.example.notification.sender.SenderRegistry;
public class DeliveryService {
    private static final int MAX_ATTEMPTS = 3;
    private final TemplateService templateService;
    private final SenderRegistry senderRegistry;
    private final InMemoryDeliveryRepository deliveryRepository;
    public DeliveryService(TemplateService templateService, SenderRegistry senderRegistry,
                           InMemoryDeliveryRepository deliveryRepository) {
        this.templateService = templateService; this.senderRegistry = senderRegistry; this.deliveryRepository = deliveryRepository;
    }
    public NotificationDelivery deliver(Notification notification, NotificationChannel channel, User user) {
        NotificationDelivery delivery = new NotificationDelivery(notification.notificationId(), channel);
        deliveryRepository.save(delivery);
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            if (attempt > 1) delivery.incrementRetryCount();
            Message message = templateService.generateMessage(notification, channel, user);
            SendResult result;
            try { result = senderRegistry.getSender(channel).send(message); }
            catch (RuntimeException ex) { result = SendResult.failure(ex.getMessage()); }
            if (result.success()) { delivery.markSent(); break; }
            delivery.markFailed(result.failureReason() == null ? "Unknown provider error" : result.failureReason());
        }
        return delivery;
    }
}
