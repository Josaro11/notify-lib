package com.acme.notify;

import com.acme.notify.api.command.NotificationCommand;
import com.acme.notify.api.content.EmailContent;
import com.acme.notify.api.content.SmsContent;
import com.acme.notify.api.model.ChannelType;
import com.acme.notify.api.model.Recipient;
import com.acme.notify.api.result.DispatchResult;
import com.acme.notify.api.result.ErrorCode;
import com.acme.notify.channels.IChannelSender;
import com.acme.notify.core.NotificationDispatcher;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotificationDispatcherTest {

    private static Clock fixedClock() {
        return Clock.fixed(Instant.parse("2026-02-11T00:00:00Z"), ZoneOffset.UTC);
    }

    @Test
    void dispatch_whenContentMismatch_shouldReturnFail_CONTENT_MISMATCH() {
        Map<ChannelType, IChannelSender> senders = new EnumMap<>(ChannelType.class);
        NotificationDispatcher dispatcher = new NotificationDispatcher(senders, fixedClock());

        NotificationCommand cmd = new NotificationCommand(
                ChannelType.EMAIL,
                Recipient.email("a@b.com"),
                new SmsContent("hola"), // mismatch
                Map.of()
        );

        DispatchResult res = dispatcher.dispatch(cmd);

        assertFalse(res.success());
        assertEquals("N/A", res.requestId());
        assertEquals(Instant.parse("2026-02-11T00:00:00Z"), res.at());

        assertTrue(res.optionalError().isPresent());
        assertEquals(ErrorCode.CONTENT_MISMATCH, res.error().code());
    }

    @Test
    void dispatch_whenNoSenderRegistered_shouldReturnFail_UNSUPPORTED_CHANNEL() {
        Map<ChannelType, IChannelSender> senders = new EnumMap<>(ChannelType.class);
        NotificationDispatcher dispatcher = new NotificationDispatcher(senders, fixedClock());

        NotificationCommand cmd = new NotificationCommand(
                ChannelType.EMAIL,
                Recipient.email("a@b.com"),
                new EmailContent("s", "b"),
                Map.of()
        );

        DispatchResult res = dispatcher.dispatch(cmd);

        assertFalse(res.success());
        assertEquals("N/A", res.requestId());
        assertEquals(ErrorCode.UNSUPPORTED_CHANNEL, res.error().code());
    }

    @Test
    void dispatch_whenSenderThrowsIllegalArgument_shouldReturnFail_VALIDATION_ERROR() {
        IChannelSender sender = mock(IChannelSender.class);
        when(sender.send(any())).thenThrow(new IllegalArgumentException("bad"));

        Map<ChannelType, IChannelSender> senders = new EnumMap<>(ChannelType.class);
        senders.put(ChannelType.EMAIL, sender);

        NotificationDispatcher dispatcher = new NotificationDispatcher(senders, fixedClock());

        NotificationCommand cmd = new NotificationCommand(
                ChannelType.EMAIL,
                Recipient.email("a@b.com"),
                new EmailContent("s", "b"),
                Map.of()
        );

        DispatchResult res = dispatcher.dispatch(cmd);

        assertFalse(res.success());
        assertEquals("N/A", res.requestId());
        assertEquals(ErrorCode.VALIDATION_ERROR, res.error().code());
    }
}
