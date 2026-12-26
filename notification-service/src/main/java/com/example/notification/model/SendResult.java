package com.example.notification.model;
public record SendResult(boolean success, String failureReason) {
    public static SendResult ok() { return new SendResult(true, null); }
    public static SendResult failure(String reason) { return new SendResult(false, reason); }
}
