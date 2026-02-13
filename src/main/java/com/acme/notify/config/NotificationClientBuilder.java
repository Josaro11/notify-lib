package com.acme.notify.config;

import com.acme.notify.api.client.INotificationClient;
import com.acme.notify.api.model.ChannelType;
import com.acme.notify.channels.EmailSender;
import com.acme.notify.channels.IChannelSender;
import com.acme.notify.channels.PushSender;
import com.acme.notify.channels.SmsSender;
import com.acme.notify.core.DefaultNotificationClient;
import com.acme.notify.core.NotificationDispatcher;
import com.acme.notify.ports.*;

import java.time.Clock;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class NotificationClientBuilder {

    private final Map<ChannelType, IChannelSender> senders = new EnumMap<>(ChannelType.class);
    private Clock clock = Clock.systemUTC();

    private IFailurePolicy failurePolicy = IFailurePolicy.tryNextOnAnyException();

    public NotificationClientBuilder clock(Clock clock) {
        this.clock = clock;
        return this;
    }

    public NotificationClientBuilder failurePolicy(IFailurePolicy policy) {
        this.failurePolicy = (policy == null) ? IFailurePolicy.tryNextOnAnyException() : policy;
        return this;
    }

    public NotificationClientBuilder email(List<? extends IEmailProviderPort> providers) {
        IEmailProviderPort provider = wrapFallbackEmail(providers);
        senders.put(ChannelType.EMAIL, new EmailSender(provider, clock));
        return this;
    }

    public final NotificationClientBuilder sms(List<? extends ISmsProviderPort> providers) {
        ISmsProviderPort provider = wrapFallbackSms(providers);
        senders.put(ChannelType.SMS, new SmsSender(provider, clock));
        return this;
    }

    public final NotificationClientBuilder push(List<? extends IPushProviderPort> providers) {
        IPushProviderPort provider = wrapFallbackPush(providers);
        senders.put(ChannelType.PUSH, new PushSender(provider, clock));
        return this;
    }

    public NotificationClientBuilder register(IChannelSender sender) {
        senders.put(sender.channel(), sender);
        return this;
    }

    public INotificationClient build() {
        var dispatcher = new NotificationDispatcher(senders, clock);
        return new DefaultNotificationClient(dispatcher);
    }

    // -------- fallback wrapping helpers --------

    private IEmailProviderPort wrapFallbackEmail(List<? extends IEmailProviderPort> providers) {
        if (providers == null || providers.isEmpty()) {
            throw new IllegalArgumentException("email providers required");
        }
        if (providers.size() == 1) return providers.getFirst();

        IProviderPort<EmailRequest> fp = new FallbackProvider<>(providers, failurePolicy);
        return fp::send;
    }

    private ISmsProviderPort wrapFallbackSms(List<? extends ISmsProviderPort> providers) {
        if (providers == null || providers.isEmpty()) {
            throw new IllegalArgumentException("sms providers required");
        }
        if (providers.size() == 1) return providers.getFirst();

        IProviderPort<SmsRequest> fp = new FallbackProvider<>(providers, failurePolicy);
        return fp::send;
    }

    private IPushProviderPort wrapFallbackPush(List<? extends IPushProviderPort> providers) {
        if (providers == null || providers.isEmpty()) throw new IllegalArgumentException("push providers required");
        if (providers.size() == 1) return providers.getFirst();

        IProviderPort<PushRequest> fp = new FallbackProvider<>(providers, failurePolicy);
        return fp::send;
    }
}