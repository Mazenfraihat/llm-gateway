package com.mazen.gateway.infrastructure.store;

import com.mazen.gateway.domain.model.ChatResult;
import com.mazen.gateway.domain.port.ResponseCache;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryResponseCache implements ResponseCache {

    private final Map<String, ChatResult> entries = new ConcurrentHashMap<>();

    @Override
    public Optional<ChatResult> get(String key) {
        return Optional.ofNullable(entries.get(key));
    }

    @Override
    public void put(String key, ChatResult result) {
        entries.put(key, result);
    }

    public void clear() {
        entries.clear();
    }
}
