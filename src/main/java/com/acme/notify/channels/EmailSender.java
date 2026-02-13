package com.acme.notify.channels;

import com.acme.notify.api.content.EmailContent;
import com.acme.notify.api.model.ChannelType;
import com.acme.notify.api.result.DispatchResult;
import com.acme.notify.api.result.ErrorCode;
import com.acme.notify.api.result.ErrorDetail;
import com.acme.notify.core.InternalRequest;
import com.acme.notify.ports.EmailRequest;
import com.acme.notify.ports.IEmailProviderPort;
import com.acme.notify.ports.ProviderResponse;

import java.time.Clock;

public final class EmailSender implements IChannelSender {

    private final IEmailProviderPort provider;
    private final Clock clock;

    public EmailSender(IEmailProviderPort provider, Clock clock) {
        this.provider = provider;
        this.clock = clock;
    }

    @Override public ChannelType channel() { return ChannelType.EMAIL; }

    @Override
    public DispatchResult send(InternalRequest req) {
        try {
            String to = req.recipient().email()
                    .orElseThrow(() -> new IllegalArgumentException("recipient email missing"));

            if (!(req.content() instanceof EmailContent ec)) {
                return DispatchResult.fail(req.id(),
                        new ErrorDetail(ErrorCode.CONTENT_MISMATCH, "EmailContent expected", null),
                        clock.instant());
            }

            ProviderResponse res = provider.send(new EmailRequest(to, ec.subject(), ec.body()));
            return DispatchResult.ok(req.id(), res.providerMessageId(), clock.instant());

        } catch (IllegalArgumentException ve) {
            return DispatchResult.fail(req.id(),
                    new ErrorDetail(ErrorCode.VALIDATION_ERROR, ve.getMessage(), ve),
                    clock.instant());
        } catch (Exception ex) {
            return DispatchResult.fail(req.id(),
                    new ErrorDetail(ErrorCode.PROVIDER_ERROR, "Email provider failed", ex),
                    clock.instant());
        }
    }
}
