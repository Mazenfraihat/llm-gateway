package com.mazen.gateway.domain.model;

public record ChatResult(String answer, String model, int promptTokens, int answerTokens,
                         double cost, boolean cached, boolean fallbackUsed) {

    public static ChatResult from(ModelResult result, boolean fallbackUsed) {
        return new ChatResult(result.answer(), result.model(), result.promptTokens(),
                result.answerTokens(), result.cost(), false, fallbackUsed);
    }

    public ChatResult asCached() {
        return new ChatResult(answer, model, promptTokens, answerTokens, 0.0, true, false);
    }

    public int totalTokens() {
        return promptTokens + answerTokens;
    }
}