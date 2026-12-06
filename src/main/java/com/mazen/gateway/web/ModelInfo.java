package com.mazen.gateway.web;

import com.mazen.gateway.application.ModelStatus;

public record ModelInfo(String name, double costPer1k, int latencyMs, int quality, boolean up) {

    public static ModelInfo from(ModelStatus status) {
        return new ModelInfo(status.name(), status.costPer1k(), status.latencyMs(), status.quality(), status.up());
    }
}
