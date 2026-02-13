package com.acme.notify;

import com.acme.notify.ports.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FallbackSmsProviderTest {

    @Test
    void sms_should_fallback_to_second_provider() throws Exception {
        ISmsProviderPort p1 = mock(ISmsProviderPort.class);
        ISmsProviderPort p2 = mock(ISmsProviderPort.class);

        SmsRequest req = new SmsRequest("+525512345678", "hola");

        when(p1.send(req)).thenThrow(new RuntimeException("twilio timeout"));
        when(p2.send(req)).thenReturn(new ProviderResponse("other-ok"));

        var fp = new FallbackProvider<SmsRequest>(List.of(p1, p2), IFailurePolicy.tryNextOnAnyException());

        ProviderResponse res = fp.send(req);

        assertEquals("other-ok", res.providerMessageId());
        verify(p1).send(req);
        verify(p2).send(req);
    }
}