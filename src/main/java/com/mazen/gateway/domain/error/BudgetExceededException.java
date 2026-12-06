package com.mazen.gateway.domain.error;

public class BudgetExceededException extends GatewayException {

    public BudgetExceededException(double budget) {
        super("BUDGET_EXCEEDED", 402, String.format("Budget of $%.2f used", budget));
    }
}
