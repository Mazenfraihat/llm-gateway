package com.mazen.gateway.domain.routing;

import com.mazen.gateway.domain.model.LlmModel;

import java.util.Comparator;
import java.util.List;

public class CheapestStrategy implements RoutingStrategy {

    @Override
    public List<LlmModel> rank(List<LlmModel> models) {
        return models.stream().sorted(Comparator.comparingDouble(LlmModel::costPer1k)).toList();
    }
}
