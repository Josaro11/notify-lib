package com.acme.notify.ports;

public record SmsRequest(String toE164, String body) { }
