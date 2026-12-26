package com.example.notification;
import com.example.notification.model.*;
import com.example.notification.repository.*;
import com.example.notification.sender.SenderRegistry;
import com.example.notification.service.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        // 1. Sample user data (normally loaded from a user service/database).
        User user = new User("user-101", "madhav@example.com", "+919876543210", "device-token-101");
        Map<String, User> users = new HashMap<>(); users.put(user.userId(), user);

        // 2. Configure subscription and channel preferences.
        SubscriptionService subscriptionService = new SubscriptionService();
        subscriptionService.subscribe(user.userId(), "flipkart-orders");
        PreferenceService preferenceService = new PreferenceService();
        preferenceService.setPreference(new NotificationPreference(user.userId(), "flipkart-orders",
                NotificationType.ORDER_UPDATE, Set.of(NotificationChannel.EMAIL, NotificationChannel.SMS, NotificationChannel.PUSH)));

        // 3. Wire dependencies (manual dependency injection).
        InMemoryNotificationRepository notificationRepository = new InMemoryNotificationRepository();
        InMemoryDeliveryRepository deliveryRepository = new InMemoryDeliveryRepository();
        TemplateService templateService = new TemplateService();
        SenderRegistry senderRegistry = new SenderRegistry();
        DeliveryService deliveryService = new DeliveryService(templateService, senderRegistry, deliveryRepository);
        NotificationService notificationService = new NotificationService(subscriptionService, preferenceService,
                notificationRepository, deliveryService, users);

        // 4. Client application submits a request.
        NotificationRequest request = new NotificationRequest("req-1", "order-9001-shipped", "flipkart-orders",
                user.userId(), NotificationType.ORDER_UPDATE, Priority.HIGH,
                Map.of("message", "Good news! Your order #9001 has been shipped."));

        System.out.println("\nFirst request:");
        System.out.println(notificationService.sendNotification(request));

        System.out.println("\nSame request again (idempotency check):");
        System.out.println(notificationService.sendNotification(request));

        System.out.println("\nSaved deliveries:");
        for (NotificationDelivery d : deliveryRepository.findAll()) {
            System.out.printf("channel=%s, status=%s, retries=%d, failure=%s%n",
                    d.getChannel(), d.getStatus(), d.getRetryCount(), d.getLastFailureReason());
        }
    }
}
