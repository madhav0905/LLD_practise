package com.example.notification.model;
import java.util.Map;

public record NotificationRequest(String requestId, String idempotencyKey, String clientId,
                                  String userId, NotificationType type, Priority priority,
                                  Map<String, String> data) {
    public NotificationRequest {
        if (requestId == null || requestId.isBlank()) throw new IllegalArgumentException("requestId is required");
        if (idempotencyKey == null || idempotencyKey.isBlank()) throw new IllegalArgumentException("idempotencyKey is required");
        if (clientId == null || clientId.isBlank()) throw new IllegalArgumentException("clientId is required");
        if (userId == null || userId.isBlank()) throw new IllegalArgumentException("userId is required");
        if (type == null || priority == null) throw new IllegalArgumentException("type and priority are required");
        data = data == null ? Map.of() : Map.copyOf(data);
    }
}
