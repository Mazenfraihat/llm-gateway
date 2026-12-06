package com.mazen.gateway.domain.routing;

import com.mazen.gateway.domain.model.Mode;

public class RoutingStrategyFactory {

    public RoutingStrategy forMode(Mode mode) {
        return switch (mode) {
            case CHEAPEST -> new CheapestStrategy();
            case FASTEST -> new FastestStrategy();
            case BEST -> new BestQualityStrategy();
        };
    }
}
