package com.acme.notify.api.command;

import com.acme.notify.api.content.INotificationContent;
import com.acme.notify.api.model.ChannelType;
import com.acme.notify.api.model.Recipient;

import java.util.Map;

public record NotificationCommand(
        ChannelType channel,
        Recipient recipient,
        INotificationContent content,
        Map<String, String> metadata
) {
    public NotificationCommand {
        if (channel == null) throw new IllegalArgumentException("channel is required");
        if (recipient == null) throw new IllegalArgumentException("recipient is required");
        if (content == null) throw new IllegalArgumentException("content is required");
        metadata = (metadata == null) ? Map.of() : Map.copyOf(metadata);
    }
}