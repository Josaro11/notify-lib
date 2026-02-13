package com.acme.notify.ports;

public interface IProviderPort<REQ> {
    ProviderResponse send(REQ request) throws Exception;
}