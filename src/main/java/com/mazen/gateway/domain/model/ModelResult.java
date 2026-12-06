package com.mazen.gateway.domain.model;

public record ModelResult(String model, String answer, int promptTokens, int answerTokens, double cost) {
}