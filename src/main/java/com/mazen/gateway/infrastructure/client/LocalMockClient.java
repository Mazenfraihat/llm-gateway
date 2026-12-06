package com.mazen.gateway.infrastructure.client;

public class LocalMockClient extends MockVendorClient {

    public static final String MODEL_NAME = "local-mock";

    public LocalMockClient(int latencyMs, boolean simulateLatency) {
        super(MODEL_NAME, latencyMs, simulateLatency);
    }

    public String run(String prompt) {
        return reply(prompt);
    }
}
