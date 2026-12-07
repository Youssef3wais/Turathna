package com.turathna.publishing.service;

public interface IOutboxDispatcher {

    /** Publishes pending outbox events and marks successful deliveries. */
    void dispatchPendingEvents();
}
