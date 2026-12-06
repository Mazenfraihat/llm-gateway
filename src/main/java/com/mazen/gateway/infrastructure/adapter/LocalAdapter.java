package com.mazen.gateway.infrastructure.adapter;

import com.mazen.gateway.infrastructure.client.LocalMockClient;

public class LocalAdapter extends MockModelAdapter {

    private final LocalMockClient client;

    public LocalAdapter(LocalMockClient client, double costPer1k, int latencyMs, int quality) {
        super(LocalMockClient.MODEL_NAME, costPer1k, latencyMs, quality);
        this.client = client;
    }

    @Override
    protected String callVendor(String prompt) {
        return client.run(prompt);
    }
}
