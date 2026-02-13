package com.acme.notify.ports;

import java.util.List;

public final class FallbackProvider<REQ> implements IProviderPort<REQ> {

    private final List<IProviderPort<REQ>> providers;
    private final IFailurePolicy failurePolicy;

    public FallbackProvider(List<? extends IProviderPort<REQ>> providers, IFailurePolicy failurePolicy) {
        if (providers == null || providers.isEmpty()) {
            throw new IllegalArgumentException("At least one provider is required");
        }
        this.providers = List.copyOf(providers);
        this.failurePolicy = (failurePolicy == null)
                ? IFailurePolicy.tryNextOnAnyException()
                : failurePolicy;
    }

    @Override
    public ProviderResponse send(REQ request) throws Exception {
        Exception last = null;

        for (IProviderPort<REQ> p : providers) {
            try {
                return p.send(request);
            } catch (Exception ex) {
                last = ex;
                if (!failurePolicy.shouldTryNext(ex)) {
                    throw ex; // error “no recuperable”: no seguimos
                }
            }
        }
        throw last != null ? last : new RuntimeException("All providers failed");
    }
}
