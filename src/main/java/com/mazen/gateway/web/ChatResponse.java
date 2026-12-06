package com.mazen.gateway.web;

import com.mazen.gateway.domain.model.ChatResult;

public record ChatResponse(String answer, String model, int promptTokens, int answerTokens,
                           double cost, boolean cached, boolean fallbackUsed) {

    public static ChatResponse from(ChatResult result) {
        return new ChatResponse(result.answer(), result.model(), result.promptTokens(),
                result.answerTokens(), result.cost(), result.cached(), result.fallbackUsed());
    }
}
