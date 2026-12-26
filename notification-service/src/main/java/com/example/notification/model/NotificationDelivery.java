package com.example.notification.model;
import java.time.Instant;
import java.util.UUID;
public class NotificationDelivery {
    private final String deliveryId = UUID.randomUUID().toString();
    private final String notificationId;
    private final NotificationChannel channel;
    private DeliveryStatus status = DeliveryStatus.PENDING;
    private int retryCount;
    private String lastFailureReason;
    private Instant lastAttemptAt;

    public NotificationDelivery(String notificationId, NotificationChannel channel) {
        this.notificationId = notificationId; this.channel = channel;
    }
    public String getDeliveryId() { return deliveryId; }
    public String getNotificationId() { return notificationId; }
    public NotificationChannel getChannel() { return channel; }
    public DeliveryStatus getStatus() { return status; }
    public int getRetryCount() { return retryCount; }
    public String getLastFailureReason() { return lastFailureReason; }
    public Instant getLastAttemptAt() { return lastAttemptAt; }
    public void markSent() { status = DeliveryStatus.SENT; lastFailureReason = null; lastAttemptAt = Instant.now(); }
    public void markFailed(String reason) { status = DeliveryStatus.FAILED; lastFailureReason = reason; lastAttemptAt = Instant.now(); }
    public void incrementRetryCount() { retryCount++; }
}
