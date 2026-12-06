package com.mazen.gateway.support;

import com.mazen.gateway.domain.error.ModelUnavailableException;
import com.mazen.gateway.domain.model.LlmModel;
import com.mazen.gateway.domain.model.ModelResult;

public class FakeModel implements LlmModel {

    private final String name;
    private final double costPer1k;
    private final int latencyMs;
    private final int quality;
    private boolean up = true;
    private int calls;

    public FakeModel(String name, double costPer1k, int latencyMs, int quality) {
        this.name = name;
        this.costPer1k = costPer1k;
        this.latencyMs = latencyMs;
        this.quality = quality;
    }

    public FakeModel down() {
        this.up = false;
        return this;
    }

    public int calls() {
        return calls;
    }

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
        if (!up) {
            throw new ModelUnavailableException(name);
        }
        calls++;
        return new ModelResult(name, "[" + name + "] " + prompt, 1, 1, costPer1k);
    }
}
