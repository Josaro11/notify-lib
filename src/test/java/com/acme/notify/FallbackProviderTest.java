package com.acme.notify;

import com.acme.notify.ports.FallbackProvider;
import com.acme.notify.ports.IFailurePolicy;
import com.acme.notify.ports.IProviderPort;
import com.acme.notify.ports.ProviderResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FallbackProviderTest {

    @Test
    void should_return_first_successful_provider_response() throws Exception {
        @SuppressWarnings("unchecked")
        IProviderPort<String> p1 = mock(IProviderPort.class);
        @SuppressWarnings("unchecked")
        IProviderPort<String> p2 = mock(IProviderPort.class);

        when(p1.send("req")).thenThrow(new RuntimeException("p1 down"));
        when(p2.send("req")).thenReturn(new ProviderResponse("ok-2"));

        var fp = new FallbackProvider<>(List.of(p1, p2), IFailurePolicy.tryNextOnAnyException());

        ProviderResponse res = fp.send("req");

        assertEquals("ok-2", res.providerMessageId());
        verify(p1).send("req");
        verify(p2).send("req");
        verifyNoMoreInteractions(p1, p2);
    }

    @Test
    void should_throw_last_exception_when_all_providers_fail() throws Exception {
        @SuppressWarnings("unchecked")
        IProviderPort<String> p1 = mock(IProviderPort.class);
        @SuppressWarnings("unchecked")
        IProviderPort<String> p2 = mock(IProviderPort.class);

        RuntimeException e1 = new RuntimeException("e1");
        RuntimeException e2 = new RuntimeException("e2");

        when(p1.send("req")).thenThrow(e1);
        when(p2.send("req")).thenThrow(e2);

        var fp = new FallbackProvider<>(List.of(p1, p2), IFailurePolicy.tryNextOnAnyException());

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> fp.send("req"));
        assertSame(e2, thrown);

        verify(p1).send("req");
        verify(p2).send("req");
    }

    @Test
    void should_stop_and_not_try_next_when_policy_returns_false() throws Exception {
        @SuppressWarnings("unchecked")
        IProviderPort<String> p1 = mock(IProviderPort.class);
        @SuppressWarnings("unchecked")
        IProviderPort<String> p2 = mock(IProviderPort.class);

        RuntimeException permanent = new RuntimeException("permanent");

        when(p1.send("req")).thenThrow(permanent);

        IFailurePolicy policy = ex -> false; // nunca intentar el siguiente
        var fp = new FallbackProvider<>(List.of(p1, p2), policy);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> fp.send("req"));
        assertSame(permanent, thrown);

        verify(p1).send("req");
        verifyNoInteractions(p2);
    }
}