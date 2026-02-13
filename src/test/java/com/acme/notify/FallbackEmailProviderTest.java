package com.acme.notify;

import com.acme.notify.ports.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class FallbackEmailProviderTest {

    @Test
    void email_should_fallback_to_second_provider() throws Exception {
        IEmailProviderPort p1 = mock(IEmailProviderPort.class);
        IEmailProviderPort p2 = mock(IEmailProviderPort.class);

        EmailRequest req = new EmailRequest("a@b.com", "sub", "body");

        when(p1.send(req)).thenThrow(new RuntimeException("sendgrid down"));
        when(p2.send(req)).thenReturn(new ProviderResponse("mailgun-ok"));

        var fp = new FallbackProvider<EmailRequest>(List.of(p1, p2), IFailurePolicy.tryNextOnAnyException());

        ProviderResponse res = fp.send(req);

        assertEquals("mailgun-ok", res.providerMessageId());
        verify(p1).send(req);
        verify(p2).send(req);
    }

    @Test
    void email_should_stop_when_policy_says_no() throws Exception {
        IEmailProviderPort p1 = mock(IEmailProviderPort.class);
        IEmailProviderPort p2 = mock(IEmailProviderPort.class);

        EmailRequest req = new EmailRequest("a@b.com", "sub", "body");

        RuntimeException permanent = new RuntimeException("401 invalid api key");
        when(p1.send(req)).thenThrow(permanent);

        IFailurePolicy policy = ex -> false;

        var fp = new FallbackProvider<EmailRequest>(List.of(p1, p2), policy);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> fp.send(req));
        assertSame(permanent, thrown);

        verify(p1).send(req);
        verifyNoInteractions(p2);
    }
}