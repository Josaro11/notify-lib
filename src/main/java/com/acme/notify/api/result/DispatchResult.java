package com.acme.notify.api.result;

import java.time.Instant;
import java.util.Optional;

public record DispatchResult(
        boolean success,
        String requestId,
        String providerMessageId,
        ErrorDetail error,
        Instant at
) {
    public static DispatchResult ok(String requestId, String providerMessageId, Instant at) {
        return new DispatchResult(true, requestId, providerMessageId, null, at);
    }
    public static DispatchResult fail(String requestId, ErrorDetail error, Instant at) {
        return new DispatchResult(false, requestId, null, error, at);
    }
    public Optional<ErrorDetail> optionalError() { return Optional.ofNullable(error); }
}