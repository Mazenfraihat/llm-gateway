package com.mazen.gateway.support;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

public class MutableClock extends Clock {

    private final Instant start = Instant.parse("2026-01-01T00:00:00Z");
    private Instant now = start;

    public synchronized void advance(Duration duration) {
        now = now.plus(duration);
    }

    public synchronized void reset() {
        now = start;
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public synchronized Instant instant() {
        return now;
    }
}
