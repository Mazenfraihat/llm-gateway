package com.mazen.gateway.infrastructure.model;

import com.mazen.gateway.domain.error.ModelUnavailableException;
import com.mazen.gateway.domain.model.LlmModel;
import com.mazen.gateway.domain.model.ModelResult;

public class AvailabilityProxy implements LlmModel {

    private final LlmModel delegate;
    private final ModelRegistry registry;

    public AvailabilityProxy(LlmModel delegate, ModelRegistry registry) {
        this.delegate = delegate;
        this.registry = registry;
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

    @Override
    public ModelResult complete(String prompt) {
        if (!registry.isUp(name())) {
            throw new ModelUnavailableException(name());
        }
        return delegate.complete(prompt);
    }
}
