package com.mazen.gateway.infrastructure.adapter;

import com.mazen.gateway.infrastructure.client.ClaudeMockClient;

public class ClaudeAdapter extends MockModelAdapter {

    private final ClaudeMockClient client;

    public ClaudeAdapter(ClaudeMockClient client, double costPer1k, int latencyMs, int quality) {
        super(ClaudeMockClient.MODEL_NAME, costPer1k, latencyMs, quality);
        this.client = client;
    }

    @Override
    protected String callVendor(String prompt) {
        return client.sendMessage(prompt);
    }
}
