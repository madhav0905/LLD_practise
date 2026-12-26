package com.example.notification.sender;
import com.example.notification.model.NotificationChannel;
import java.util.*;
public class SenderRegistry {
    private final Map<NotificationChannel, NotificationSender> senders = new EnumMap<>(NotificationChannel.class);
    public SenderRegistry() {
        senders.put(NotificationChannel.EMAIL, new EmailSender());
        senders.put(NotificationChannel.SMS, new SmsSender());
        senders.put(NotificationChannel.PUSH, new PushSender());
    }
    public NotificationSender getSender(NotificationChannel channel) {
        NotificationSender sender = senders.get(channel);
        if (sender == null) throw new IllegalArgumentException("No sender configured for " + channel);
        return sender;
    }
}
