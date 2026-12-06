package com.mazen.gateway.domain.routing;

import com.mazen.gateway.domain.model.LlmModel;

import java.util.Comparator;
import java.util.List;

public class BestQualityStrategy implements RoutingStrategy {

    @Override
    public List<LlmModel> rank(List<LlmModel> models) {
        return models.stream().sorted(Comparator.comparingInt(LlmModel::quality).reversed()).toList();
    }
}
