package com.acme.notify;

import com.acme.notify.api.content.PushContent;
import com.acme.notify.api.model.ChannelType;
import com.acme.notify.api.model.Recipient;
import com.acme.notify.api.result.DispatchResult;
import com.acme.notify.api.result.ErrorCode;
import com.acme.notify.channels.PushSender;
import com.acme.notify.core.InternalRequest;
import com.acme.notify.ports.IPushProviderPort;
import com.acme.notify.ports.ProviderResponse;
import com.acme.notify.ports.PushRequest;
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
class PushSenderTest {

    private static Clock fixedClock() {
        return Clock.fixed(Instant.parse("2026-02-11T00:00:00Z"), ZoneOffset.UTC);
    }

    @Test
    void send_whenOk_shouldMapPushRequest_andReturnOk() throws Exception {
        IPushProviderPort provider = mock(IPushProviderPort.class);
        when(provider.send(any(PushRequest.class))).thenReturn(new ProviderResponse("push-1"));

        PushSender sender = new PushSender(provider, fixedClock());

        InternalRequest req = new InternalRequest(
                "id-1",
                ChannelType.PUSH,
                Recipient.push("dev-token"),
                new PushContent("t", "b"),
                Map.of()
        );

        DispatchResult res = sender.send(req);

        assertTrue(res.success());
        assertEquals("push-1", res.providerMessageId());

        ArgumentCaptor<PushRequest> captor = ArgumentCaptor.forClass(PushRequest.class);
        verify(provider).send(captor.capture());

        PushRequest sent = captor.getValue();
        assertEquals("dev-token", sent.deviceToken());
        assertEquals("t", sent.title());
        assertEquals("b", sent.body());
    }

    @Test
    void send_whenDeviceTokenMissing_shouldFailValidation_andNotCallProvider() throws Exception {
        IPushProviderPort provider = mock(IPushProviderPort.class);
        PushSender sender = new PushSender(provider, fixedClock());

        InternalRequest req = new InternalRequest(
                "id-1",
                ChannelType.PUSH,
                Recipient.email("x@y.com"), // no token
                new PushContent("t", "b"),
                Map.of()
        );

        DispatchResult res = sender.send(req);

        assertFalse(res.success());
        assertEquals(ErrorCode.VALIDATION_ERROR, res.error().code());
        verify(provider, never()).send(any());
    }
}
