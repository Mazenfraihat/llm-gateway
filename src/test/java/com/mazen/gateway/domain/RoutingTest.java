package com.mazen.gateway.domain;

import com.mazen.gateway.domain.model.LlmModel;
import com.mazen.gateway.domain.model.Mode;
import com.mazen.gateway.domain.routing.*;
import com.mazen.gateway.support.Samples;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoutingTest {

    private final List<LlmModel> models = Samples.threeModels();

    private List<String> names(List<LlmModel> ranked) {
        return ranked.stream().map(LlmModel::name).toList();
    }

    @Test
    void cheapestRanksByLowestCost() {
        assertEquals(List.of("local", "claude", "gpt"), names(new CheapestStrategy().rank(models)));
    }

    @Test
    void fastestRanksByLowestLatency() {
        assertEquals(List.of("claude", "gpt", "local"), names(new FastestStrategy().rank(models)));
    }

    @Test
    void bestQualityRanksByHighestQuality() {
        assertEquals(List.of("claude", "gpt", "local"), names(new BestQualityStrategy().rank(models)));
    }

    @Test
    void strategiesDoNotChangeTheInputList() {
        new CheapestStrategy().rank(models);
        assertEquals(List.of("claude", "gpt", "local"), names(models));
    }

    @Test
    void factoryReturnsStrategyForEachMode() {
        RoutingStrategyFactory factory = new RoutingStrategyFactory();
        assertInstanceOf(CheapestStrategy.class, factory.forMode(Mode.CHEAPEST));
        assertInstanceOf(FastestStrategy.class, factory.forMode(Mode.FASTEST));
        assertInstanceOf(BestQualityStrategy.class, factory.forMode(Mode.BEST));
    }
}
