package com.example.notification.model;
import java.time.Instant;
import java.util.UUID;
public record Notification(String notificationId, String idempotencyKey, String clientId,
                           String userId, NotificationType type, Priority priority,
                           String message, Instant createdAt) {
    public static Notification create(String key, String clientId, String userId, NotificationType type,
                                      Priority priority, String message) {
        return new Notification(UUID.randomUUID().toString(), key, clientId, userId, type,
                priority, message, Instant.now());
    }
}
