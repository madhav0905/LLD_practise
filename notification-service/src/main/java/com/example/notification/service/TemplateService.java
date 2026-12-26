package com.example.notification.service;
import com.example.notification.model.*;
public class TemplateService {
    public Message generateMessage(Notification notification, NotificationChannel channel, User user) {
        String body = notification.message();
        return switch (channel) {
            case EMAIL -> new Message(user.email(), "Notification: " + notification.type(), body);
            case SMS -> new Message(user.phone(), null, body);
            case PUSH -> new Message(user.deviceToken(), "Update: " + notification.type(), body);
        };
    }
}
