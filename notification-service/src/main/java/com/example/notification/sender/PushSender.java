package com.example.notification.sender;
import com.example.notification.model.*;
public class PushSender implements NotificationSender {
    @Override public SendResult send(Message message) {
        System.out.println("[PUSH] To=" + message.recipient() + " | " + message.subject() + " | " + message.body());
        return SendResult.ok();
    }
}
