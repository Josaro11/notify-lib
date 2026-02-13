package com.acme.notify.channels;

import com.acme.notify.api.model.ChannelType;
import com.acme.notify.api.result.DispatchResult;
import com.acme.notify.core.InternalRequest;

public interface IChannelSender {
    ChannelType channel();
    DispatchResult send(InternalRequest req);
}