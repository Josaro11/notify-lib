package com.acme.notify;

import com.acme.notify.api.content.EmailContent;
import com.acme.notify.api.content.PushContent;
import com.acme.notify.api.content.SmsContent;
import com.acme.notify.api.model.Recipient;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecipientAndContentValidationTest {

    @Test
    void recipient_email_shouldExposeOnlyEmail() {
        Recipient r = Recipient.email("a@b.com");
        assertTrue(r.email().isPresent());
        assertTrue(r.phoneE164().isEmpty());
        assertTrue(r.deviceToken().isEmpty());
    }

    @Test
    void recipient_sms_shouldExposeOnlyPhone() {
        Recipient r = Recipient.sms("+521234567890");
        assertTrue(r.email().isEmpty());
        assertTrue(r.phoneE164().isPresent());
        assertTrue(r.deviceToken().isEmpty());
    }

    @Test
    void recipient_push_shouldExposeOnlyToken() {
        Recipient r = Recipient.push("token");
        assertTrue(r.email().isEmpty());
        assertTrue(r.phoneE164().isEmpty());
        assertTrue(r.deviceToken().isPresent());
    }

    @Test
    void emailContent_whenBodyBlank_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> new EmailContent("s", "  "));
    }

    @Test
    void emailContent_whenSubjectNull_shouldDefaultEmpty() {
        EmailContent c = new EmailContent(null, "body");
        assertEquals("", c.subject());
    }

    @Test
    void smsContent_whenBlank_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> new SmsContent(""));
    }

    @Test
    void pushContent_whenBlank_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> new PushContent("t", ""));
    }

    @Test
    void pushContent_whenTitleNull_shouldDefaultEmpty() {
        PushContent c = new PushContent(null, "body");
        assertEquals("", c.title());
    }
}
