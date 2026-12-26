package com.example.notification.repository;
import com.example.notification.model.Notification;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public class InMemoryNotificationRepository {
    private final Map<String, Notification> byId = new ConcurrentHashMap<>();
    private final Map<String, Notification> byKey = new ConcurrentHashMap<>();
    public Optional<Notification> findByIdempotencyKey(String key) { return Optional.ofNullable(byKey.get(key)); }
    public void save(Notification notification) {
        Notification existing = byKey.putIfAbsent(notification.idempotencyKey(), notification);
        if (existing != null) throw new IllegalStateException("Duplicate idempotency key");
        byId.put(notification.notificationId(), notification);
    }
    public List<Notification> findAll() { return List.copyOf(byId.values()); }
}
