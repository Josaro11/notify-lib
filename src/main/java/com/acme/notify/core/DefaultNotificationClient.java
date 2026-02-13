package com.acme.notify.core;

import com.acme.notify.api.client.INotificationClient;
import com.acme.notify.api.command.NotificationCommand;
import com.acme.notify.api.result.DispatchResult;

public final class DefaultNotificationClient implements INotificationClient {

    private final NotificationDispatcher dispatcher;

    public DefaultNotificationClient(NotificationDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    @Override
    public DispatchResult send(NotificationCommand command) {
        return dispatcher.dispatch(command);
    }
}
