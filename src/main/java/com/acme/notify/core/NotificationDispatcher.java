package com.acme.notify.core;

import com.acme.notify.api.command.NotificationCommand;
import com.acme.notify.api.content.EmailContent;
import com.acme.notify.api.content.INotificationContent;
import com.acme.notify.api.content.PushContent;
import com.acme.notify.api.content.SmsContent;
import com.acme.notify.api.model.ChannelType;
import com.acme.notify.api.result.DispatchResult;
import com.acme.notify.api.result.ErrorCode;
import com.acme.notify.api.result.ErrorDetail;
import com.acme.notify.channels.IChannelSender;

import java.time.Clock;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

public final class NotificationDispatcher {

    private final Map<ChannelType, IChannelSender> senders;
    private final Clock clock;

    public NotificationDispatcher(Map<ChannelType, IChannelSender> senders, Clock clock) {
        this.senders = new EnumMap<>(senders);
        this.clock = clock;
    }

    public DispatchResult dispatch(NotificationCommand cmd) {
        try {
            if (!isCompatible(cmd.channel(), cmd.content())) {
                return DispatchResult.fail("N/A",
                        new ErrorDetail(ErrorCode.CONTENT_MISMATCH,
                                "Content " + cmd.content().getClass().getSimpleName()
                                        + " is not valid for channel " + cmd.channel(),
                                null),
                        clock.instant());
            }

            IChannelSender sender = senders.get(cmd.channel());
            if (sender == null) {
                return DispatchResult.fail("N/A",
                        new ErrorDetail(ErrorCode.UNSUPPORTED_CHANNEL,
                                "No sender registered for " + cmd.channel(),
                                null),
                        clock.instant());
            }

            String id = UUID.randomUUID().toString();
            InternalRequest req = new InternalRequest(id, cmd.channel(), cmd.recipient(), cmd.content(), cmd.metadata());
            return sender.send(req);

        } catch (IllegalArgumentException ve) {
            return DispatchResult.fail("N/A",
                    new ErrorDetail(ErrorCode.VALIDATION_ERROR, ve.getMessage(), ve),
                    clock.instant());
        } catch (Exception e) {
            return DispatchResult.fail("N/A",
                    new ErrorDetail(ErrorCode.PROVIDER_ERROR, "Unexpected error", e),
                    clock.instant());
        }
    }

    private boolean isCompatible(ChannelType ch, INotificationContent c) {
        return switch (ch) {
            case EMAIL -> c instanceof EmailContent;
            case SMS  -> c instanceof SmsContent;
            case PUSH -> c instanceof PushContent;
        };
    }
}