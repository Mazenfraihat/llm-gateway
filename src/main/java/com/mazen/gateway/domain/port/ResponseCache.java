package com.mazen.gateway.domain.port;

import com.mazen.gateway.domain.model.ChatResult;

import java.util.Optional;

public interface ResponseCache {

    Optional<ChatResult> get(String key);

    void put(String key, ChatResult result);
}
