package com.mazen.gateway.infrastructure.adapter;

import com.mazen.gateway.infrastructure.client.GptMockClient;

public class GptAdapter extends MockModelAdapter {

    private final GptMockClient client;

    public GptAdapter(GptMockClient client, double costPer1k, int latencyMs, int quality) {
        super(GptMockClient.MODEL_NAME, costPer1k, latencyMs, quality);
        this.client = client;
    }

    @Override
    protected String callVendor(String prompt) {
        return client.createCompletion(prompt);
    }
}
