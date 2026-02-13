package com.acme.notify.ports;

public record EmailRequest(String to, String subject, String body) { }