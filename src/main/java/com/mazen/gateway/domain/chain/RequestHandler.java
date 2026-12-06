package com.mazen.gateway.domain.chain;

import com.mazen.gateway.domain.model.ChatResult;
import com.mazen.gateway.domain.model.GatewayRequest;

public abstract class RequestHandler {

    private RequestHandler next;

    public RequestHandler setNext(RequestHandler next) {
        this.next = next;
        return next;
    }

    public abstract ChatResult handle(GatewayRequest request);

    protected ChatResult passOn(GatewayRequest request) {
        return next.handle(request);
    }
}
