package com.acme.notify;

import com.acme.notify.api.client.INotificationClient;
import com.acme.notify.api.command.NotificationCommand;
import com.acme.notify.api.content.EmailContent;
import com.acme.notify.api.content.SmsContent;
import com.acme.notify.api.model.ChannelType;
import com.acme.notify.api.model.Recipient;
import com.acme.notify.api.result.DispatchResult;
import com.acme.notify.api.result.ErrorCode;
import com.acme.notify.ports.EmailRequest;
import com.acme.notify.ports.IEmailProviderPort;
import com.acme.notify.ports.ProviderResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationClientIntegrationTest {

    private static Clock fixedClock() {
        return Clock.fixed(Instant.parse("2026-02-11T00:00:00Z"), ZoneOffset.UTC);
    }

    @Test
    void sendEmail_success_shouldReturnOk_andCallProvider() throws Exception {
        IEmailProviderPort provider = mock(IEmailProviderPort.class);
        when(provider.send(any(EmailRequest.class))).thenReturn(new ProviderResponse("pmid-1"));

        INotificationClient client = INotificationClient.builder()
                .clock(fixedClock())
                .email(List.of(provider))
                .build();

        NotificationCommand cmd = new NotificationCommand(
                ChannelType.EMAIL,
                Recipient.email("x@y.com"),
                new EmailContent("sub", "body"),
                Map.of("trace", "t1")
        );

        DispatchResult res = client.send(cmd);

        assertTrue(res.success());
        assertNotNull(res.requestId());
        assertEquals("pmid-1", res.providerMessageId());
        assertEquals(Instant.parse("2026-02-11T00:00:00Z"), res.at());

        verify(provider, times(1)).send(any(EmailRequest.class));
    }

    @Test
    void sendEmail_withFallback_firstFails_secondSucceeds_shouldCallBothInOrder() throws Exception {
        IEmailProviderPort p1 = mock(IEmailProviderPort.class);
        IEmailProviderPort p2 = mock(IEmailProviderPort.class);

        when(p1.send(any(EmailRequest.class))).thenThrow(new RuntimeException("fail-1"));
        when(p2.send(any(EmailRequest.class))).thenReturn(new ProviderResponse("pmid-2"));

        INotificationClient client = INotificationClient.builder()
                .clock(fixedClock())
                .email(List.of(p1, p2))
                .build();

        NotificationCommand cmd = new NotificationCommand(
                ChannelType.EMAIL,
                Recipient.email("x@y.com"),
                new EmailContent("sub", "body"),
                Map.of()
        );

        DispatchResult res = client.send(cmd);

        assertTrue(res.success());
        assertEquals("pmid-2", res.providerMessageId());

        InOrder inOrder = inOrder(p1, p2);
        inOrder.verify(p1).send(any(EmailRequest.class));
        inOrder.verify(p2).send(any(EmailRequest.class));
        inOrder.verifyNoMoreInteractions();
    }

    @Test
    void send_whenChannelContentMismatch_shouldFailContentMismatch() {
        INotificationClient client = INotificationClient.builder()
                .clock(fixedClock())
                .email(List.of(req -> new ProviderResponse("x"))) // sender existe, pero mismatch se detecta antes
                .build();

        NotificationCommand cmd = new NotificationCommand(
                ChannelType.EMAIL,
                Recipient.email("x@y.com"),
                new SmsContent("hola"), // mismatch
                Map.of()
        );

        DispatchResult res = client.send(cmd);

        assertFalse(res.success());
        assertEquals("N/A", res.requestId());
        assertEquals(ErrorCode.CONTENT_MISMATCH, res.error().code());
    }

    @Test
    void send_whenChannelNotRegistered_shouldFailUnsupportedChannel() {
        INotificationClient client = INotificationClient.builder()
                .clock(fixedClock())
                // no registramos EMAIL/SMS/PUSH
                .build();

        NotificationCommand cmd = new NotificationCommand(
                ChannelType.EMAIL,
                Recipient.email("x@y.com"),
                new EmailContent("s", "b"),
                Map.of()
        );

        DispatchResult res = client.send(cmd);

        assertFalse(res.success());
        assertEquals("N/A", res.requestId());
        assertEquals(ErrorCode.UNSUPPORTED_CHANNEL, res.error().code());
    }
}

