package com.mazen.gateway.domain.chain;

import com.mazen.gateway.domain.error.BudgetExceededException;
import com.mazen.gateway.domain.model.ChatResult;
import com.mazen.gateway.domain.model.GatewayRequest;

public class BudgetHandler extends RequestHandler {

    @Override
    public ChatResult handle(GatewayRequest request) {
        if (!request.getAccount().hasBudgetLeft()) {
            throw new BudgetExceededException(request.getAccount().getBudget());
        }
        return passOn(request);
    }
}
