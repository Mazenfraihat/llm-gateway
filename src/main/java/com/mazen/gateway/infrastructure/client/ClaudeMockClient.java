package com.mazen.gateway.infrastructure.client;

public class ClaudeMockClient extends MockVendorClient {

    public static final String MODEL_NAME = "claude-mock";

    public ClaudeMockClient(int latencyMs, boolean simulateLatency) {
        super(MODEL_NAME, latencyMs, simulateLatency);
    }

    public String sendMessage(String text) {
        return reply(text);
    }
}
