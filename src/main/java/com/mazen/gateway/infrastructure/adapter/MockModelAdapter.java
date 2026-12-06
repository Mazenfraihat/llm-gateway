package com.mazen.gateway.infrastructure.adapter;

import com.mazen.gateway.domain.model.LlmModel;
import com.mazen.gateway.domain.model.ModelResult;

public abstract class MockModelAdapter implements LlmModel {

    private final String name;
    private final double costPer1k;
    private final int latencyMs;
    private final int quality;

    protected MockModelAdapter(String name, double costPer1k, int latencyMs, int quality) {
        this.name = name;
        this.costPer1k = costPer1k;
        this.latencyMs = latencyMs;
        this.quality = quality;
    }

    protected abstract String callVendor(String prompt);

    @Override
    public String name() {
        return name;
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
        return new ModelResult(name, callVendor(prompt), 0, 0, 0.0);
    }
}
