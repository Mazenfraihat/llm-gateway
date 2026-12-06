package com.mazen.gateway.domain.chain;

import com.mazen.gateway.domain.model.ChatResult;
import com.mazen.gateway.domain.model.GatewayRequest;
import com.mazen.gateway.domain.port.ResponseCache;

import java.util.Optional;

public class CacheHandler extends RequestHandler {

    private final ResponseCache cache;

    public CacheHandler(ResponseCache cache) {
        this.cache = cache;
    }

    @Override
    public ChatResult handle(GatewayRequest request) {
        String key = request.getMode() + ":" + request.getPrompt();
        Optional<ChatResult> hit = cache.get(key);
        if (hit.isPresent()) {
            return hit.get().asCached();
        }
        ChatResult result = passOn(request);
        cache.put(key, result);
        return result;
    }
}
