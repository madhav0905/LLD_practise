package com.example.notification.sender;
import com.example.notification.model.*;
public class EmailSender implements NotificationSender {
    @Override public SendResult send(Message message) {
        System.out.println("[EMAIL] To=" + message.recipient() + " | Subject=" + message.subject() + " | " + message.body());
        return SendResult.ok();
    }
}
