package com.mazen.gateway.infrastructure.client;

public class LocalMockClient {

    private final int latencyMs;
    private final boolean simulateLatency;

    public LocalMockClient(int latencyMs, boolean simulateLatency) {
        this.latencyMs = latencyMs;
        this.simulateLatency = simulateLatency;
    }

    public String run(String prompt) {
        if (simulateLatency) {
            try {
                Thread.sleep(latencyMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return "[local-mock] " + prompt;
    }
}
