package com.mazen.gateway.infrastructure.model;

import com.mazen.gateway.domain.model.LlmModel;

public abstract class ModelDecorator implements LlmModel {

    protected final LlmModel delegate;

    protected ModelDecorator(LlmModel delegate) {
        this.delegate = delegate;
    }

    @Override
    public String name() {
        return delegate.name();
    }

    @Override
    public double costPer1k() {
        return delegate.costPer1k();
    }

    @Override
    public int latencyMs() {
        return delegate.latencyMs();
    }

    @Override
    public int quality() {
        return delegate.quality();
    }
}
