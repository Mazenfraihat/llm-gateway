package com.mazen.gateway.infrastructure.model;

import com.mazen.gateway.domain.error.ModelNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ModelRegistry {

    private final Map<String, Boolean> status = new ConcurrentHashMap<>();

    public void register(String name) {
        status.putIfAbsent(name, true);
    }

    public boolean isUp(String name) {
        Boolean up = status.get(name);
        if (up == null) {
            throw new ModelNotFoundException(name);
        }
        return up;
    }

    public void setUp(String name, boolean up) {
        if (!status.containsKey(name)) {
            throw new ModelNotFoundException(name);
        }
        status.put(name, up);
    }

    public void resetAll() {
        status.replaceAll((name, up) -> true);
    }
}
