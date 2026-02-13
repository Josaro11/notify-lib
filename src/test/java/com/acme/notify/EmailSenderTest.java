package com.acme.notify;

import com.acme.notify.api.content.EmailContent;
import com.acme.notify.api.model.ChannelType;
import com.acme.notify.api.model.Recipient;
import com.acme.notify.api.result.DispatchResult;
import com.acme.notify.api.result.ErrorCode;
import com.acme.notify.channels.EmailSender;
import com.acme.notify.core.InternalRequest;
import com.acme.notify.ports.EmailRequest;
import com.acme.notify.ports.IEmailProviderPort;
import com.acme.notify.ports.ProviderResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailSenderTest {

    private static Clock fixedClock() {
        return Clock.fixed(Instant.parse("2026-02-11T00:00:00Z"), ZoneOffset.UTC);
    }

    @Test
    void send_whenOk_shouldMapEmailRequest_andReturnOk() throws Exception {
        IEmailProviderPort provider = mock(IEmailProviderPort.class);
        when(provider.send(any(EmailRequest.class))).thenReturn(new ProviderResponse("pmid-1"));

        EmailSender sender = new EmailSender(provider, fixedClock());

        InternalRequest req = new InternalRequest(
                "id-1",
                ChannelType.EMAIL,
                Recipient.email("x@y.com"),
                new EmailContent("hello", "body"),
                Map.of()
        );

        DispatchResult res = sender.send(req);

        assertTrue(res.success());
        assertEquals("id-1", res.requestId());
        assertEquals("pmid-1", res.providerMessageId());
        assertEquals(Instant.parse("2026-02-11T00:00:00Z"), res.at());

        ArgumentCaptor<EmailRequest> captor = ArgumentCaptor.forClass(EmailRequest.class);
        verify(provider).send(captor.capture());

        EmailRequest sent = captor.getValue();
        assertEquals("x@y.com", sent.to());
        assertEquals("hello", sent.subject());
        assertEquals("body", sent.body());
    }

    @Test
    void send_whenRecipientEmailMissing_shouldFailValidation_andNotCallProvider() throws Exception {
        IEmailProviderPort provider = mock(IEmailProviderPort.class);
        EmailSender sender = new EmailSender(provider, fixedClock());

        InternalRequest req = new InternalRequest(
                "id-1",
                ChannelType.EMAIL,
                Recipient.sms("+521234567890"), // no email
                new EmailContent("s", "b"),
                Map.of()
        );

        DispatchResult res = sender.send(req);

        assertFalse(res.success());
        assertEquals("id-1", res.requestId());
        assertEquals(ErrorCode.VALIDATION_ERROR, res.error().code());

        verify(provider, never()).send(any());
    }

    @Test
    void send_whenProviderThrows_shouldFail_PROVIDER_ERROR() throws Exception {
        IEmailProviderPort provider = mock(IEmailProviderPort.class);
        when(provider.send(any(EmailRequest.class))).thenThrow(new RuntimeException("boom"));

        EmailSender sender = new EmailSender(provider, fixedClock());

        InternalRequest req = new InternalRequest(
                "id-1",
                ChannelType.EMAIL,
                Recipient.email("x@y.com"),
                new EmailContent("s", "b"),
                Map.of()
        );

        DispatchResult res = sender.send(req);

        assertFalse(res.success());
        assertEquals(ErrorCode.PROVIDER_ERROR, res.error().code());
    }
}
