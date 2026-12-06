package com.mazen.gateway.infrastructure.client;

public class GptMockClient {

    private final int latencyMs;
    private final boolean simulateLatency;

    public GptMockClient(int latencyMs, boolean simulateLatency) {
        this.latencyMs = latencyMs;
        this.simulateLatency = simulateLatency;
    }

    public String createCompletion(String input) {
        if (simulateLatency) {
            try {
                Thread.sleep(latencyMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return "[gpt-mock] " + input;
    }
}
