package com.mazen.gateway.infrastructure.adapter;

import com.mazen.gateway.domain.model.LlmModel;
import com.mazen.gateway.domain.model.ModelResult;
import com.mazen.gateway.infrastructure.client.ClaudeMockClient;

public class ClaudeAdapter implements LlmModel {

    private final ClaudeMockClient client;
    private final double costPer1k;
    private final int latencyMs;
    private final int quality;

    public ClaudeAdapter(ClaudeMockClient client, double costPer1k, int latencyMs, int quality) {
        this.client = client;
        this.costPer1k = costPer1k;
        this.latencyMs = latencyMs;
        this.quality = quality;
    }

    @Override
    public String name() {
        return "claude-mock";
    }

    @Override
    public double costPer1k() {
        return costPer1k;
    }

    @Override
    public int latencyMs() {
        return latencyMs;
    }

    @Override
    public int quality() {
        return quality;
    }

    @Override
    public ModelResult complete(String prompt) {
        return new ModelResult(name(), client.sendMessage(prompt), 0, 0, 0.0);
    }
}
