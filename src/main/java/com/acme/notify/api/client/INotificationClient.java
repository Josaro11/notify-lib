package com.acme.notify.api.client;

import com.acme.notify.api.command.NotificationCommand;
import com.acme.notify.api.result.DispatchResult;
import com.acme.notify.config.NotificationClientBuilder;

public interface INotificationClient {
    DispatchResult send(NotificationCommand command);

    static NotificationClientBuilder builder() {
        return new NotificationClientBuilder();
    }
}
