package com.mazen.gateway.application;

import com.mazen.gateway.domain.model.LlmModel;
import com.mazen.gateway.domain.port.ModelCatalog;
import com.mazen.gateway.infrastructure.model.ModelRegistry;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ModelAdminService {

    private final ModelCatalog catalog;
    private final ModelRegistry registry;

    public ModelAdminService(ModelCatalog catalog, ModelRegistry registry) {
        this.catalog = catalog;
        this.registry = registry;
    }

    public List<ModelStatus> listModels() {
        return catalog.all().stream().map(this::statusOf).toList();
    }

    public ModelStatus setStatus(String name, boolean up) {
        registry.setUp(name, up);
        return catalog.all().stream()
                .filter(model -> model.name().equals(name))
                .map(this::statusOf)
                .findFirst()
                .orElseThrow();
    }

    private ModelStatus statusOf(LlmModel model) {
        return new ModelStatus(model.name(), model.costPer1k(), model.latencyMs(), model.quality(),
                registry.isUp(model.name()));
    }
}
