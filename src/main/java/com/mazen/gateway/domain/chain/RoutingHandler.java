package com.mazen.gateway.domain.chain;

import com.mazen.gateway.domain.error.AllModelsUnavailableException;
import com.mazen.gateway.domain.error.ModelUnavailableException;
import com.mazen.gateway.domain.model.ChatResult;
import com.mazen.gateway.domain.model.GatewayRequest;
import com.mazen.gateway.domain.model.LlmModel;
import com.mazen.gateway.domain.port.ModelCatalog;
import com.mazen.gateway.domain.routing.RoutingStrategyFactory;

import java.util.List;

public class RoutingHandler extends RequestHandler {

    private final ModelCatalog catalog;
    private final RoutingStrategyFactory strategies;

    public RoutingHandler(ModelCatalog catalog, RoutingStrategyFactory strategies) {
        this.catalog = catalog;
        this.strategies = strategies;
    }

    @Override
    public ChatResult handle(GatewayRequest request) {
        List<LlmModel> ranked = strategies.forMode(request.getMode()).rank(catalog.all());
        boolean fallbackUsed = false;
        for (LlmModel model : ranked) {
            try {
                return ChatResult.from(model.complete(request.getPrompt()), fallbackUsed);
            } catch (ModelUnavailableException e) {
                fallbackUsed = true;
            }
        }
        throw new AllModelsUnavailableException();
    }
}
