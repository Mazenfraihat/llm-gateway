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

    private static final Duration RATE_LIMIT_WINDOW = Duration.ofMinutes(1);

    private static class Window {

        private final Instant start;
        private int requests;

        Window(Instant start) {
            this.start = start;
        }

        boolean hasEnded(Instant now) {
            return !now.isBefore(start.plus(RATE_LIMIT_WINDOW));
        }
    }

    private final Clock clock;
    private final Map<String, Window> windows = new HashMap<>();

    public RateLimitHandler(Clock clock) {
        this.clock = clock;
    }

    @Override
    public ChatResult handle(GatewayRequest request) {
        registerRequest(request.getAccount().getKey(), request.getAccount().getRequestsPerMinute());
        return passOn(request);
    }

    private synchronized void registerRequest(String key, int limit) {
        Window window = currentWindow(key);
        if (window.requests >= limit) {
            throw new RateLimitedException(limit);
        }
        window.requests++;
    }

    private Window currentWindow(String key) {
        Instant now = clock.instant();
        Window window = windows.get(key);
        if (window == null || window.hasEnded(now)) {
            window = new Window(now);
            windows.put(key, window);
        }
        return window;
    }
}
