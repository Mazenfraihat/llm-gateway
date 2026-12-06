package com.mazen.gateway.domain.error;

public class ModelNotFoundException extends GatewayException {

    public ModelNotFoundException(String name) {
        super("MODEL_NOT_FOUND", 404, "No model named " + name);
    }
}
