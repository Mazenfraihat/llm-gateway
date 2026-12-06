package com.mazen.gateway.domain.error;

public class ModelUnavailableException extends GatewayException {

    public ModelUnavailableException(String model) {
        super("MODEL_UNAVAILABLE", 503, "Model " + model + " is down");
    }
}
