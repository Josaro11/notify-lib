package com.acme.notify.api.content;

public record EmailContent(String subject, String body) implements INotificationContent {
    public EmailContent {
        subject = (subject == null) ? "" : subject;
        if (body == null || body.isBlank()) throw new IllegalArgumentException("Email body is required");
    }
}