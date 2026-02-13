package com.acme.notify.api.content;

public record PushContent(String title, String body) implements INotificationContent {
    public PushContent {
        title = (title == null) ? "" : title;
        if (body == null || body.isBlank()) throw new IllegalArgumentException("Push body is required");
    }
}