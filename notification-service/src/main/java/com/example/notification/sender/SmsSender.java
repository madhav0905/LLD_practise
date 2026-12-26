package com.example.notification.sender;
import com.example.notification.model.*;
public class SmsSender implements NotificationSender {
    @Override public SendResult send(Message message) {
        System.out.println("[SMS] To=" + message.recipient() + " | " + message.body());
        return SendResult.ok();
    }
}
