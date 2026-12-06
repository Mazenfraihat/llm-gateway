package com.mazen.gateway.infrastructure.model;

import com.mazen.gateway.domain.error.ModelUnavailableException;
import com.mazen.gateway.domain.model.LlmModel;
import com.mazen.gateway.domain.model.ModelResult;

public class AvailabilityProxy extends ModelDecorator {

    private final ModelRegistry registry;

    public AvailabilityProxy(LlmModel delegate, ModelRegistry registry) {
        super(delegate);
        this.registry = registry;
    }

    @Override
    public ModelResult complete(String prompt) {
        if (!registry.isUp(name())) {
            throw new ModelUnavailableException(name());
        }
        return delegate.complete(prompt);
    }
}
