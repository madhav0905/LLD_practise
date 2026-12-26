package com.example.notification.service;
import com.example.notification.model.ClientSubscription;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
public class SubscriptionService {
    private final Map<String, ClientSubscription> subscriptions = new ConcurrentHashMap<>();
    private String key(String userId, String clientId) { return userId + "::" + clientId; }
    public void subscribe(String userId, String clientId) { subscriptions.put(key(userId, clientId), new ClientSubscription(userId, clientId, true)); }
    public void unsubscribe(String userId, String clientId) { subscriptions.put(key(userId, clientId), new ClientSubscription(userId, clientId, false)); }
    public boolean isSubscribed(String userId, String clientId) {
        ClientSubscription s = subscriptions.get(key(userId, clientId)); return s != null && s.subscribed();
    }
}
