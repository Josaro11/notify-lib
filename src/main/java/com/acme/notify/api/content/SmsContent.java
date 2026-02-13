package com.acme.notify.api.content;

public record SmsContent(String body) implements INotificationContent {
    public SmsContent {
        if (body == null || body.isBlank()) throw new IllegalArgumentException("SMS body is required");
    }
}