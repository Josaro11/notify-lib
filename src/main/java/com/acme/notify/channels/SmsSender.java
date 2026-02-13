package com.acme.notify.channels;

import com.acme.notify.api.content.SmsContent;
import com.acme.notify.api.model.ChannelType;
import com.acme.notify.api.result.DispatchResult;
import com.acme.notify.api.result.ErrorCode;
import com.acme.notify.api.result.ErrorDetail;
import com.acme.notify.core.InternalRequest;
import com.acme.notify.ports.ISmsProviderPort;
import com.acme.notify.ports.ProviderResponse;
import com.acme.notify.ports.SmsRequest;

import java.time.Clock;

public final class SmsSender implements IChannelSender {

    private final ISmsProviderPort provider;
    private final Clock clock;

    public SmsSender(ISmsProviderPort provider, Clock clock) {
        this.provider = provider;
        this.clock = clock;
    }

    @Override public ChannelType channel() { return ChannelType.SMS; }

    @Override
    public DispatchResult send(InternalRequest req) {
        try {
            String to = req.recipient().phoneE164()
                    .orElseThrow(() -> new IllegalArgumentException("recipient phone missing (E.164)"));

            if (!(req.content() instanceof SmsContent sc)) {
                return DispatchResult.fail(req.id(),
                        new ErrorDetail(ErrorCode.CONTENT_MISMATCH, "SmsContent expected", null),
                        clock.instant());
            }

            ProviderResponse res = provider.send(new SmsRequest(to, sc.body()));
            return DispatchResult.ok(req.id(), res.providerMessageId(), clock.instant());

        } catch (IllegalArgumentException ve) {
            return DispatchResult.fail(req.id(),
                    new ErrorDetail(ErrorCode.VALIDATION_ERROR, ve.getMessage(), ve),
                    clock.instant());
        } catch (Exception ex) {
            return DispatchResult.fail(req.id(),
                    new ErrorDetail(ErrorCode.PROVIDER_ERROR, "SMS provider failed", ex),
                    clock.instant());
        }
    }
}
