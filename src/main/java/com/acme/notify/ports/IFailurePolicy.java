package com.acme.notify.ports;

@FunctionalInterface
public interface IFailurePolicy {
    boolean shouldTryNext(Exception ex);
    static IFailurePolicy tryNextOnAnyException() {
        return ex -> true;
    }
}
