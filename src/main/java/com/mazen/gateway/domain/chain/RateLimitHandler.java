package com.mazen.gateway.domain.chain;

import com.mazen.gateway.domain.error.RateLimitedException;
import com.mazen.gateway.domain.model.ChatResult;
import com.mazen.gateway.domain.model.GatewayRequest;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class RateLimitHandler extends RequestHandler {

    private static final Duration WINDOW = Duration.ofMinutes(1);

    private final Clock clock;
    private final Map<String, Instant> windowStart = new HashMap<>();
    private final Map<String, Integer> counts = new HashMap<>();

    public RateLimitHandler(Clock clock) {
        this.clock = clock;
    }

    @Override
    public ChatResult handle(GatewayRequest request) {
        String key = request.getAccount().getKey();
        int limit = request.getAccount().getRequestsPerMinute();
        registerRequest(key, limit);
        return passOn(request);
    }

    private synchronized void registerRequest(String key, int limit) {
        Instant now = clock.instant();
        Instant start = windowStart.get(key);
        if (start == null || !now.isBefore(start.plus(WINDOW))) {
            windowStart.put(key, now);
            counts.put(key, 0);
        }
        if (counts.get(key) >= limit) {
            throw new RateLimitedException(limit);
        }
        counts.merge(key, 1, Integer::sum);
    }
}
