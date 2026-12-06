package com.mazen.gateway.domain.error;

public class AllModelsUnavailableException extends GatewayException {

    public AllModelsUnavailableException() {
        super("ALL_MODELS_UNAVAILABLE", 503, "No model could answer");
    }
}
