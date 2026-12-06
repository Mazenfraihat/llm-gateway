package com.mazen.gateway.support;

import com.mazen.gateway.domain.chain.RequestHandler;
import com.mazen.gateway.domain.model.ChatResult;
import com.mazen.gateway.domain.model.GatewayRequest;

public class StubHandler extends RequestHandler {

    private final ChatResult result;
    private GatewayRequest received;
    private int calls;

    public StubHandler(ChatResult result) {
        this.result = result;
    }

    public GatewayRequest received() {
        return received;
    }

    public int calls() {
        return calls;
    }

    @Override
    public ChatResult handle(GatewayRequest request) {
        received = request;
        calls++;
        return result;
    }
}
