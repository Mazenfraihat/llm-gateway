package com.mazen.gateway.infrastructure.client;

public abstract class MockVendorClient {

    private final String modelName;
    private final int latencyMs;
    private final boolean simulateLatency;

    protected MockVendorClient(String modelName, int latencyMs, boolean simulateLatency) {
        this.modelName = modelName;
        this.latencyMs = latencyMs;
        this.simulateLatency = simulateLatency;
    }

    protected String reply(String text) {
        waitForLatency();
        return "[" + modelName + "] " + text;
    }

    private void waitForLatency() {
        if (!simulateLatency) {
            return;
        }
        try {
            Thread.sleep(latencyMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
