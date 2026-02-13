package com.acme.notify;

import com.acme.notify.ports.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FallbackPushProviderTest {

    @Test
    void push_should_fallback_to_second_provider() throws Exception {
        IPushProviderPort p1 = mock(IPushProviderPort.class);
        IPushProviderPort p2 = mock(IPushProviderPort.class);

        PushRequest req = new PushRequest("token", "title", "body");

        when(p1.send(req)).thenThrow(new RuntimeException("fcm 500"));
        when(p2.send(req)).thenReturn(new ProviderResponse("apns-ok"));

        var fp = new FallbackProvider<PushRequest>(List.of(p1, p2), IFailurePolicy.tryNextOnAnyException());

        ProviderResponse res = fp.send(req);

        assertEquals("apns-ok", res.providerMessageId());
        verify(p1).send(req);
        verify(p2).send(req);
    }
}