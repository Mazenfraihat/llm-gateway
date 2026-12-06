package com.mazen.gateway.infrastructure.model;

import com.mazen.gateway.domain.model.LlmModel;
import com.mazen.gateway.infrastructure.adapter.ClaudeAdapter;
import com.mazen.gateway.infrastructure.adapter.GptAdapter;
import com.mazen.gateway.infrastructure.adapter.LocalAdapter;
import com.mazen.gateway.infrastructure.client.ClaudeMockClient;
import com.mazen.gateway.infrastructure.client.GptMockClient;
import com.mazen.gateway.infrastructure.client.LocalMockClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ModelFactory {

    private static final double CLAUDE_COST_PER_1K = 0.003;
    private static final int CLAUDE_LATENCY_MS = 200;
    private static final int CLAUDE_QUALITY = 5;
    private static final double GPT_COST_PER_1K = 0.010;
    private static final int GPT_LATENCY_MS = 400;
    private static final int GPT_QUALITY = 4;
    private static final double LOCAL_COST_PER_1K = 0.000;
    private static final int LOCAL_LATENCY_MS = 900;
    private static final int LOCAL_QUALITY = 2;

    private final ModelRegistry registry;
    private final boolean simulateLatency;

    public ModelFactory(ModelRegistry registry, @Value("${gateway.simulate-latency:false}") boolean simulateLatency) {
        this.registry = registry;
        this.simulateLatency = simulateLatency;
    }

    public List<LlmModel> createAll() {
        return List.of(
                stack(new ClaudeAdapter(new ClaudeMockClient(CLAUDE_LATENCY_MS, simulateLatency),
                        CLAUDE_COST_PER_1K, CLAUDE_LATENCY_MS, CLAUDE_QUALITY)),
                stack(new GptAdapter(new GptMockClient(GPT_LATENCY_MS, simulateLatency),
                        GPT_COST_PER_1K, GPT_LATENCY_MS, GPT_QUALITY)),
                stack(new LocalAdapter(new LocalMockClient(LOCAL_LATENCY_MS, simulateLatency),
                        LOCAL_COST_PER_1K, LOCAL_LATENCY_MS, LOCAL_QUALITY)));
    }

    private LlmModel stack(LlmModel adapter) {
        registry.register(adapter.name());
        return new AvailabilityProxy(new MeteredModel(adapter), registry);
    }
}
