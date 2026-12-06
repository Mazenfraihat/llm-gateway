package com.mazen.gateway.infrastructure.client;

public class GptMockClient extends MockVendorClient {

    public static final String MODEL_NAME = "gpt-mock";

    public GptMockClient(int latencyMs, boolean simulateLatency) {
        super(MODEL_NAME, latencyMs, simulateLatency);
    }

    public String createCompletion(String input) {
        return reply(input);
    }
}
