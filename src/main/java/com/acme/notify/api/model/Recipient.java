package com.acme.notify.api.model;

import java.util.Optional;

public final class Recipient {
    private final String email;
    private final String phoneE164;
    private final String deviceToken;

    private Recipient(String email, String phoneE164, String deviceToken) {
        this.email = email;
        this.phoneE164 = phoneE164;
        this.deviceToken = deviceToken;
    }

    public static Recipient email(String email) { return new Recipient(email, null, null); }
    public static Recipient sms(String phoneE164) { return new Recipient(null, phoneE164, null); }
    public static Recipient push(String deviceToken) { return new Recipient(null, null, deviceToken); }

    public Optional<String> email() { return Optional.ofNullable(email); }
    public Optional<String> phoneE164() { return Optional.ofNullable(phoneE164); }
    public Optional<String> deviceToken() { return Optional.ofNullable(deviceToken); }
}