package com.example.notification.service;
import com.example.notification.model.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public class PreferenceService {
    private final Map<String, NotificationPreference> preferences = new ConcurrentHashMap<>();
    private String key(String userId, String clientId, NotificationType type) { return userId + "::" + clientId + "::" + type; }
    public void setPreference(NotificationPreference preference) {
        preferences.put(key(preference.userId(), preference.clientId(), preference.type()), preference);
    }
    public Set<NotificationChannel> getAllowedChannels(String userId, String clientId, NotificationType type) {
        NotificationPreference p = preferences.get(key(userId, clientId, type));
        return p == null ? Set.of() : p.channels();
    }
}
