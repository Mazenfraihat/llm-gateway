package com.mazen.gateway.domain;

import com.mazen.gateway.domain.error.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ErrorTest {

    private void check(GatewayException e, String code, int status) {
        assertEquals(code, e.getCode());
        assertEquals(status, e.getStatus());
    }

    @Test
    void exceptionsCarryCodeAndStatus() {
        check(new InvalidApiKeyException(), "INVALID_API_KEY", 401);
        check(new RateLimitedException(5), "RATE_LIMITED", 429);
        check(new BudgetExceededException(1.0), "BUDGET_EXCEEDED", 402);
        check(new ModelUnavailableException("m"), "MODEL_UNAVAILABLE", 503);
        check(new AllModelsUnavailableException(), "ALL_MODELS_UNAVAILABLE", 503);
        check(new ModelNotFoundException("m"), "MODEL_NOT_FOUND", 404);
    }

    @Test
    void messagesAreReadable() {
        assertEquals("Limit is 5 requests per minute", new RateLimitedException(5).getMessage());
        assertEquals("Budget of $1.00 used", new BudgetExceededException(1.0).getMessage());
    }
}
