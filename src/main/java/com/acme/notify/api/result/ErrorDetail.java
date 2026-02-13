package com.acme.notify.api.result;

public record ErrorDetail(ErrorCode code, String message, Throwable cause) { }