package com.mazen.gateway.infrastructure.client;

public class ClaudeMockClient {

    private final int latencyMs;
    private final boolean simulateLatency;

    public ClaudeMockClient(int latencyMs, boolean simulateLatency) {
        this.latencyMs = latencyMs;
        this.simulateLatency = simulateLatency;
    }

    public String sendMessage(String text) {
        if (simulateLatency) {
            try {
                Thread.sleep(latencyMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return "[claude-mock] " + text;
    }
}
