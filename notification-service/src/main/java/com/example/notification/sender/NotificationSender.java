package com.example.notification.sender;
import com.example.notification.model.Message;
import com.example.notification.model.SendResult;
public interface NotificationSender { SendResult send(Message message); }
