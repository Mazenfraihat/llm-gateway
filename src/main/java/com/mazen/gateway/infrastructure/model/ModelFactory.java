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

    private final ModelRegistry registry;
    private final boolean simulateLatency;

    public ModelFactory(ModelRegistry registry, @Value("${gateway.simulate-latency:false}") boolean simulateLatency) {
        this.registry = registry;
        this.simulateLatency = simulateLatency;
    }

    public List<LlmModel> createAll() {
        return List.of(
                stack(new ClaudeAdapter(new ClaudeMockClient(200, simulateLatency), 0.003, 200, 5)),
                stack(new GptAdapter(new GptMockClient(400, simulateLatency), 0.010, 400, 4)),
                stack(new LocalAdapter(new LocalMockClient(900, simulateLatency), 0.000, 900, 2)));
    }

    private LlmModel stack(LlmModel adapter) {
        registry.register(adapter.name());
        return new AvailabilityProxy(new MeteredModel(adapter), registry);
    }
}
