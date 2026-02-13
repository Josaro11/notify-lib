package com.acme.notify;

import com.acme.notify.api.content.SmsContent;
import com.acme.notify.api.model.ChannelType;
import com.acme.notify.api.model.Recipient;
import com.acme.notify.api.result.DispatchResult;
import com.acme.notify.api.result.ErrorCode;
import com.acme.notify.channels.SmsSender;
import com.acme.notify.core.InternalRequest;
import com.acme.notify.ports.ISmsProviderPort;
import com.acme.notify.ports.ProviderResponse;
import com.acme.notify.ports.SmsRequest;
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
class SmsSenderTest {

    private static Clock fixedClock() {
        return Clock.fixed(Instant.parse("2026-02-11T00:00:00Z"), ZoneOffset.UTC);
    }

    @Test
    void send_whenOk_shouldMapSmsRequest_andReturnOk() throws Exception {
        ISmsProviderPort provider = mock(ISmsProviderPort.class);
        when(provider.send(any(SmsRequest.class))).thenReturn(new ProviderResponse("sms-1"));

        SmsSender sender = new SmsSender(provider, fixedClock());

        InternalRequest req = new InternalRequest(
                "id-1",
                ChannelType.SMS,
                Recipient.sms("+521234567890"),
                new SmsContent("hi"),
                Map.of()
        );

        DispatchResult res = sender.send(req);

        assertTrue(res.success());
        assertEquals("sms-1", res.providerMessageId());

        ArgumentCaptor<SmsRequest> captor = ArgumentCaptor.forClass(SmsRequest.class);
        verify(provider).send(captor.capture());

        SmsRequest sent = captor.getValue();
        assertEquals("+521234567890", sent.toE164());
        assertEquals("hi", sent.body());
    }

    @Test
    void send_whenPhoneMissing_shouldFailValidation_andNotCallProvider() throws Exception {
        ISmsProviderPort provider = mock(ISmsProviderPort.class);
        SmsSender sender = new SmsSender(provider, fixedClock());

        InternalRequest req = new InternalRequest(
                "id-1",
                ChannelType.SMS,
                Recipient.email("x@y.com"), // no phone
                new SmsContent("hi"),
                Map.of()
        );

        DispatchResult res = sender.send(req);

        assertFalse(res.success());
        assertEquals(ErrorCode.VALIDATION_ERROR, res.error().code());
        verify(provider, never()).send(any());
    }
}
