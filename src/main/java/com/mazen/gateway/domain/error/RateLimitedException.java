package com.mazen.gateway.domain.error;

public class RateLimitedException extends GatewayException {

    public RateLimitedException(int limit) {
        super("RATE_LIMITED", 429, "Limit is " + limit + " requests per minute");
    }
}
