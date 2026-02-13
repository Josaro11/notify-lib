package com.acme.notify.ports;

public record PushRequest(String deviceToken, String title, String body) { }