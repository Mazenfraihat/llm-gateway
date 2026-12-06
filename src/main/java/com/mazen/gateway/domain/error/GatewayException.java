package com.mazen.gateway.domain.error;

public abstract class GatewayException extends RuntimeException {

    private final String code;
    private final int status;

    protected GatewayException(String code, int status, String message) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public String getCode() {
        return code;
    }

    public int getStatus() {
        return status;
    }
}
