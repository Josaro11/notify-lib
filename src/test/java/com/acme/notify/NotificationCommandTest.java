package com.acme.notify;

import com.acme.notify.api.command.NotificationCommand;
import com.acme.notify.api.content.EmailContent;
import com.acme.notify.api.model.ChannelType;
import com.acme.notify.api.model.Recipient;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class NotificationCommandTest {

    @Test
    void ctor_whenChannelNull_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () ->
                new NotificationCommand(null, Recipient.email("a@b.com"), new EmailContent("s", "b"), Map.of()));
    }

    @Test
    void ctor_whenRecipientNull_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () ->
                new NotificationCommand(ChannelType.EMAIL, null, new EmailContent("s", "b"), Map.of()));
    }

    @Test
    void ctor_whenContentNull_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () ->
                new NotificationCommand(ChannelType.EMAIL, Recipient.email("a@b.com"), null, Map.of()));
    }

    @Test
    void ctor_whenMetadataNull_shouldDefaultToEmptyImmutableMap() {
        NotificationCommand cmd = new NotificationCommand(
                ChannelType.EMAIL,
                Recipient.email("a@b.com"),
                new EmailContent("s", "body"),
                null
        );

        assertNotNull(cmd.metadata());
        assertTrue(cmd.metadata().isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> cmd.metadata().put("x", "y"));
    }

    @Test
    void ctor_whenMetadataProvided_shouldCopyDefensively_andBeImmutable() {
        Map<String, String> input = new HashMap<>();
        input.put("k", "v");

        NotificationCommand cmd = new NotificationCommand(
                ChannelType.EMAIL,
                Recipient.email("a@b.com"),
                new EmailContent("s", "body"),
                input
        );

        input.put("k", "changed");
        assertEquals("v", cmd.metadata().get("k"));
        assertThrows(UnsupportedOperationException.class, () -> cmd.metadata().put("x", "y"));
    }
}
