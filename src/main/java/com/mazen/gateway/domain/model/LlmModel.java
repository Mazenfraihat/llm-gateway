package com.mazen.gateway.domain.model;

public interface LlmModel {

    String name();

    double costPer1k();

    int latencyMs();

    int quality();

    ModelResult complete(String prompt);
}