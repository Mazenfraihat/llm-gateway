package com.mazen.gateway.infrastructure.model;

import com.mazen.gateway.domain.model.LlmModel;
import com.mazen.gateway.domain.model.ModelResult;

public class MeteredModel extends ModelDecorator {

    private static final int CHARS_PER_TOKEN = 4;
    private static final double TOKENS_PER_PRICE_UNIT = 1000.0;

    public MeteredModel(LlmModel delegate) {
        super(delegate);
    }

    @Override
    public ModelResult complete(String prompt) {
        ModelResult result = delegate.complete(prompt);
        int promptTokens = tokensFor(prompt);
        int answerTokens = tokensFor(result.answer());
        return new ModelResult(result.model(), result.answer(), promptTokens, answerTokens,
                costFor(promptTokens + answerTokens));
    }

    private int tokensFor(String text) {
        return (text.length() + CHARS_PER_TOKEN - 1) / CHARS_PER_TOKEN;
    }

    private double costFor(int tokens) {
        return tokens / TOKENS_PER_PRICE_UNIT * costPer1k();
    }
}
