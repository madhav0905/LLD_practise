package com.example.notification.service;
import com.example.notification.model.*;
import com.example.notification.repository.InMemoryNotificationRepository;
import java.util.*;
public class NotificationService {
    private final SubscriptionService subscriptionService;
    private final PreferenceService preferenceService;
    private final InMemoryNotificationRepository notificationRepository;
    private final DeliveryService deliveryService;
    private final Map<String, User> users;
    public NotificationService(SubscriptionService subscriptionService, PreferenceService preferenceService,
                               InMemoryNotificationRepository notificationRepository, DeliveryService deliveryService,
                               Map<String, User> users) {
        this.subscriptionService = subscriptionService; this.preferenceService = preferenceService;
        this.notificationRepository = notificationRepository; this.deliveryService = deliveryService;
        this.users = users;
    }
    public String sendNotification(NotificationRequest request) {
        Optional<Notification> existing = notificationRepository.findByIdempotencyKey(request.idempotencyKey());
        if (existing.isPresent()) return "DUPLICATE_REQUEST: existing notificationId=" + existing.get().notificationId();
        User user = users.get(request.userId());
        if (user == null) return "UNKNOWN_USER";
        if (!subscriptionService.isSubscribed(request.userId(), request.clientId())) return "NOT_SUBSCRIBED";
        Set<NotificationChannel> channels = preferenceService.getAllowedChannels(
                request.userId(), request.clientId(), request.type());
        if (channels.isEmpty()) return "NO_ELIGIBLE_CHANNELS";
        String body = request.data().getOrDefault("message", "You have a new " + request.type() + " notification.");
        Notification notification = Notification.create(request.idempotencyKey(), request.clientId(),
                request.userId(), request.type(), request.priority(), body);
        notificationRepository.save(notification);
        for (NotificationChannel channel : channels) deliveryService.deliver(notification, channel, user);
        return "ACCEPTED: notificationId=" + notification.notificationId();
    }
}
