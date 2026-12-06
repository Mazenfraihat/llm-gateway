package com.mazen.gateway.domain.error;

public class InvalidApiKeyException extends GatewayException {

    public InvalidApiKeyException() {
        super("INVALID_API_KEY", 401, "Unknown API key");
    }
}
