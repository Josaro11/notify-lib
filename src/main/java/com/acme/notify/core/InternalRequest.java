package com.acme.notify.core;

import com.acme.notify.api.content.INotificationContent;
import com.acme.notify.api.model.ChannelType;
import com.acme.notify.api.model.Recipient;

import java.util.Map;

public record InternalRequest(
        String id,
        ChannelType channel,
        Recipient recipient,
        INotificationContent content,
        Map<String, String> metadata
) { }