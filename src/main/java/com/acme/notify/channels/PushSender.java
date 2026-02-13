package com.acme.notify.channels;

import com.acme.notify.api.content.PushContent;
import com.acme.notify.api.model.ChannelType;
import com.acme.notify.api.result.DispatchResult;
import com.acme.notify.api.result.ErrorCode;
import com.acme.notify.api.result.ErrorDetail;
import com.acme.notify.core.InternalRequest;
import com.acme.notify.ports.IPushProviderPort;
import com.acme.notify.ports.ProviderResponse;
import com.acme.notify.ports.PushRequest;

import java.time.Clock;

public final class PushSender implements IChannelSender {

    private final IPushProviderPort provider;
    private final Clock clock;

    public PushSender(IPushProviderPort provider, Clock clock) {
        this.provider = provider;
        this.clock = clock;
    }

    @Override public ChannelType channel() { return ChannelType.PUSH; }

    @Override
    public DispatchResult send(InternalRequest req) {
        try {
            String token = req.recipient().deviceToken()
                    .orElseThrow(() -> new IllegalArgumentException("recipient device token missing"));

            if (!(req.content() instanceof PushContent pc)) {
                return DispatchResult.fail(req.id(),
                        new ErrorDetail(ErrorCode.CONTENT_MISMATCH, "PushContent expected", null),
                        clock.instant());
            }

            ProviderResponse res = provider.send(new PushRequest(token, pc.title(), pc.body()));
            return DispatchResult.ok(req.id(), res.providerMessageId(), clock.instant());

        } catch (IllegalArgumentException ve) {
            return DispatchResult.fail(req.id(),
                    new ErrorDetail(ErrorCode.VALIDATION_ERROR, ve.getMessage(), ve),
                    clock.instant());
        } catch (Exception ex) {
            return DispatchResult.fail(req.id(),
                    new ErrorDetail(ErrorCode.PROVIDER_ERROR, "Push provider failed", ex),
                    clock.instant());
        }
    }
}