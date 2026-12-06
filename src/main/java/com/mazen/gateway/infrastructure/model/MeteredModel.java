package com.mazen.gateway.infrastructure.model;

import com.mazen.gateway.domain.model.LlmModel;
import com.mazen.gateway.domain.model.ModelResult;

public class MeteredModel implements LlmModel {

    private final LlmModel delegate;

    public MeteredModel(LlmModel delegate) {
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

    @Override
    public ModelResult complete(String prompt) {
        ModelResult result = delegate.complete(prompt);
        int promptTokens = tokensFor(prompt);
        int answerTokens = tokensFor(result.answer());
        double cost = (promptTokens + answerTokens) / 1000.0 * costPer1k();
        return new ModelResult(result.model(), result.answer(), promptTokens, answerTokens, cost);
    }

    private int tokensFor(String text) {
        return (text.length() + 3) / 4;
    }
}
