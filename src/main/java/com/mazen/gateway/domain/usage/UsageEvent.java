package com.mazen.gateway.domain.usage;

import com.mazen.gateway.domain.model.ChatResult;

public record UsageEvent(String apiKey, ChatResult result) {
}
