package com.mazen.gateway.domain.usage;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class
UsagePublisher {

    private final List<UsageListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(UsageListener listener) {
        listeners.add(listener);
    }

    public void publish(UsageEvent event) {
        listeners.forEach(listener -> listener.onUsage(event));
    }
}
