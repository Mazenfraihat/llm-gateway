package com.mazen.gateway.domain;

import com.mazen.gateway.domain.model.Account;
import com.mazen.gateway.domain.model.ChatResult;
import com.mazen.gateway.domain.model.GatewayRequest;
import com.mazen.gateway.domain.model.Mode;
import com.mazen.gateway.domain.model.ModelResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {

    @Test
    void builderBuildsRequestWithAllFields() {
        Account account = new Account("k", "o", 5, 1.0);
        GatewayRequest request = GatewayRequest.builder().apiKey("k").prompt("hi").mode(Mode.BEST).account(account).build();
        assertEquals("k", request.getApiKey());
        assertEquals("hi", request.getPrompt());
        assertEquals(Mode.BEST, request.getMode());
        assertSame(account, request.getAccount());
    }

    @Test
    void builderDefaultsToCheapest() {
        assertEquals(Mode.CHEAPEST, GatewayRequest.builder().prompt("hi").build().getMode());
    }

    @Test
    void builderRejectsBlankOrNullPrompt() {
        assertThrows(IllegalArgumentException.class, () -> GatewayRequest.builder().prompt(" ").build());
        assertThrows(IllegalArgumentException.class, () -> GatewayRequest.builder().build());
    }

    @Test
    void withAccountCopiesRequestAndSetsAccount() {
        Account account = new Account("k", "o", 5, 1.0);
        GatewayRequest request = GatewayRequest.builder().apiKey("k").prompt("hi").mode(Mode.FASTEST).build();
        GatewayRequest withAccount = request.withAccount(account);
        assertSame(account, withAccount.getAccount());
        assertEquals("hi", withAccount.getPrompt());
        assertEquals(Mode.FASTEST, withAccount.getMode());
        assertNull(request.getAccount());
    }

    @Test
    void accountExposesFieldsAndTracksSpending() {
        Account account = new Account("k", "Alice", 5, 1.0);
        assertEquals("k", account.getKey());
        assertEquals("Alice", account.getOwner());
        assertEquals(5, account.getRequestsPerMinute());
        assertEquals(1.0, account.getBudget());
        assertEquals(0.0, account.getSpent());
        assertTrue(account.hasBudgetLeft());
        account.addSpent(1.0);
        assertEquals(1.0, account.getSpent());
        assertFalse(account.hasBudgetLeft());
    }

    @Test
    void chatResultFromModelResultCopiesFields() {
        ChatResult result = ChatResult.from(new ModelResult("m", "ans", 2, 3, 0.4), true);
        assertEquals(new ChatResult("ans", "m", 2, 3, 0.4, false, true), result);
    }

    @Test
    void chatResultAsCachedZeroesCostAndMarksCached() {
        ChatResult cached = new ChatResult("a", "m", 2, 3, 0.4, false, true).asCached();
        assertTrue(cached.cached());
        assertEquals(0.0, cached.cost());
        assertFalse(cached.fallbackUsed());
        assertEquals("a", cached.answer());
    }

    @Test
    void chatResultTotalTokensAddsPromptAndAnswer() {
        assertEquals(5, new ChatResult("a", "m", 2, 3, 0, false, false).totalTokens());
    }

    @Test
    void modeHasThreeValues() {
        assertArrayEquals(new Mode[]{Mode.CHEAPEST, Mode.FASTEST, Mode.BEST}, Mode.values());
        assertEquals(Mode.BEST, Mode.valueOf("BEST"));
    }

    @Test
    void modelResultHoldsValues() {
        ModelResult result = new ModelResult("m", "a", 1, 2, 0.3);
        assertEquals("m", result.model());
        assertEquals("a", result.answer());
        assertEquals(1, result.promptTokens());
        assertEquals(2, result.answerTokens());
        assertEquals(0.3, result.cost());
    }
}
