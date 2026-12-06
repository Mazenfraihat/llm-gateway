package com.mazen.gateway.infrastructure.store;

import com.mazen.gateway.domain.model.LlmModel;
import com.mazen.gateway.domain.port.ModelCatalog;
import com.mazen.gateway.infrastructure.model.ModelFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InMemoryModelCatalog implements ModelCatalog {

    private final List<LlmModel> models;

    public InMemoryModelCatalog(ModelFactory factory) {
        this.models = factory.createAll();
    }

    @Override
    public List<LlmModel> all() {
        return models;
    }
}
