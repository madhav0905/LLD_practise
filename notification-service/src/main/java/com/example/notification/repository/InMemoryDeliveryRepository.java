package com.example.notification.repository;
import com.example.notification.model.NotificationDelivery;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public class InMemoryDeliveryRepository {
    private final Map<String, NotificationDelivery> deliveries = new ConcurrentHashMap<>();
    public void save(NotificationDelivery delivery) { deliveries.put(delivery.getDeliveryId(), delivery); }
    public List<NotificationDelivery> findAll() { return List.copyOf(deliveries.values()); }
    public List<NotificationDelivery> findByNotificationId(String id) {
        return deliveries.values().stream().filter(d -> d.getNotificationId().equals(id)).toList();
    }
}
