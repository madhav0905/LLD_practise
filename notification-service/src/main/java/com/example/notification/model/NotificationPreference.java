package com.example.notification.model;
import java.util.Set;
public record NotificationPreference(String userId, String clientId, NotificationType type,
                                     Set<NotificationChannel> channels) {
    public NotificationPreference { channels = Set.copyOf(channels); }
}
