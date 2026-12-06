package com.mazen.gateway.domain.routing;

import com.mazen.gateway.domain.model.LlmModel;

import java.util.List;

public interface RoutingStrategy {

    List<LlmModel> rank(List<LlmModel> models);
}
