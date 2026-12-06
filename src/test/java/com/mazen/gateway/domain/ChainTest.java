package com.mazen.gateway.domain;

import com.mazen.gateway.domain.chain.*;
import com.mazen.gateway.domain.error.*;
import com.mazen.gateway.domain.model.Account;
import com.mazen.gateway.domain.model.ChatResult;
import com.mazen.gateway.domain.model.GatewayRequest;
import com.mazen.gateway.domain.model.Mode;
import com.mazen.gateway.domain.routing.RoutingStrategyFactory;
import com.mazen.gateway.support.FakeModel;
import com.mazen.gateway.support.MutableClock;
import com.mazen.gateway.support.Samples;
import com.mazen.gateway.support.StubHandler;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ChainTest {

    private final ChatResult stubResult = Samples.result();

    @Test
    void setNextReturnsTheNextHandlerSoCallsCanBeChained() {
        RequestHandler a = new BudgetHandler();
        RequestHandler b = new BudgetHandler();
        assertSame(b, a.setNext(b));
    }

    @Test
    void apiKeyHandlerAttachesAccountAndPassesOn() {
        Account account = Samples.account(5, 1.0);
        ApiKeyHandler handler = new ApiKeyHandler(key -> Optional.of(account));
        StubHandler next = new StubHandler(stubResult);
        handler.setNext(next);
        GatewayRequest request = GatewayRequest.builder().apiKey("key-test").prompt("hi").build();
        assertSame(stubResult, handler.handle(request));
        assertSame(account, next.received().getAccount());
    }

    @Test
    void apiKeyHandlerRejectsUnknownKey() {
        ApiKeyHandler handler = new ApiKeyHandler(key -> Optional.empty());
        handler.setNext(new StubHandler(stubResult));
        GatewayRequest request = GatewayRequest.builder().apiKey("bad").prompt("hi").build();
        assertThrows(InvalidApiKeyException.class, () -> handler.handle(request));
    }

    @Test
    void apiKeyHandlerRejectsMissingKey() {
        ApiKeyHandler handler = new ApiKeyHandler(key -> Optional.empty());
        GatewayRequest request = GatewayRequest.builder().prompt("hi").build();
        assertThrows(InvalidApiKeyException.class, () -> handler.handle(request));
    }

    @Test
    void rateLimitHandlerAllowsUpToLimitThenRejects() {
        MutableClock clock = new MutableClock();
        RateLimitHandler handler = new RateLimitHandler(clock);
        StubHandler next = new StubHandler(stubResult);
        handler.setNext(next);
        GatewayRequest request = Samples.request(Samples.account(2, 1.0), "hi", Mode.BEST);
        handler.handle(request);
        handler.handle(request);
        assertThrows(RateLimitedException.class, () -> handler.handle(request));
        assertEquals(2, next.calls());
    }

    @Test
    void rateLimitHandlerStartsNewWindowAfterOneMinute() {
        MutableClock clock = new MutableClock();
        RateLimitHandler handler = new RateLimitHandler(clock);
        handler.setNext(new StubHandler(stubResult));
        GatewayRequest request = Samples.request(Samples.account(1, 1.0), "hi", Mode.BEST);
        handler.handle(request);
        clock.advance(Duration.ofSeconds(59));
        assertThrows(RateLimitedException.class, () -> handler.handle(request));
        clock.advance(Duration.ofSeconds(1));
        assertDoesNotThrow(() -> handler.handle(request));
    }

    @Test
    void rateLimitHandlerCountsEachKeySeparately() {
        RateLimitHandler handler = new RateLimitHandler(new MutableClock());
        handler.setNext(new StubHandler(stubResult));
        GatewayRequest a = Samples.request(new Account("a", "A", 1, 1.0), "hi", Mode.BEST);
        GatewayRequest b = Samples.request(new Account("b", "B", 1, 1.0), "hi", Mode.BEST);
        handler.handle(a);
        assertDoesNotThrow(() -> handler.handle(b));
    }

    @Test
    void budgetHandlerPassesWhileBudgetLeft() {
        BudgetHandler handler = new BudgetHandler();
        handler.setNext(new StubHandler(stubResult));
        assertSame(stubResult, handler.handle(Samples.request(Samples.account(5, 1.0), "hi", Mode.BEST)));
    }

    @Test
    void budgetHandlerRejectsWhenSpent() {
        BudgetHandler handler = new BudgetHandler();
        handler.setNext(new StubHandler(stubResult));
        Account account = Samples.account(5, 1.0);
        account.addSpent(1.0);
        assertThrows(BudgetExceededException.class, () -> handler.handle(Samples.request(account, "hi", Mode.BEST)));
    }

    @Test
    void cacheHandlerStoresResultAndReturnsItCachedNextTime() {
        Map<String, ChatResult> store = new HashMap<>();
        CacheHandler handler = new CacheHandler(new MapCache(store));
        StubHandler next = new StubHandler(stubResult);
        handler.setNext(next);
        GatewayRequest request = Samples.request(Samples.account(5, 1.0), "hi", Mode.BEST);
        ChatResult first = handler.handle(request);
        ChatResult second = handler.handle(request);
        assertFalse(first.cached());
        assertTrue(second.cached());
        assertEquals(0.0, second.cost());
        assertEquals(1, next.calls());
        assertTrue(store.containsKey("BEST:hi"));
    }

    @Test
    void cacheHandlerKeyIncludesMode() {
        CacheHandler handler = new CacheHandler(new MapCache(new HashMap<>()));
        StubHandler next = new StubHandler(stubResult);
        handler.setNext(next);
        Account account = Samples.account(5, 1.0);
        handler.handle(Samples.request(account, "hi", Mode.BEST));
        handler.handle(Samples.request(account, "hi", Mode.FASTEST));
        assertEquals(2, next.calls());
    }

    @Test
    void routingHandlerUsesFirstRankedModel() {
        List<com.mazen.gateway.domain.model.LlmModel> models = Samples.threeModels();
        RoutingHandler handler = new RoutingHandler(() -> models, new RoutingStrategyFactory());
        ChatResult result = handler.handle(Samples.request(Samples.account(5, 1.0), "hi", Mode.CHEAPEST));
        assertEquals("local", result.model());
        assertFalse(result.fallbackUsed());
    }

    @Test
    void routingHandlerFallsBackAndSetsFlag() {
        List<com.mazen.gateway.domain.model.LlmModel> models = List.of(
                new FakeModel("claude", 0.003, 200, 5).down(),
                new FakeModel("gpt", 0.010, 400, 4));
        RoutingHandler handler = new RoutingHandler(() -> models, new RoutingStrategyFactory());
        ChatResult result = handler.handle(Samples.request(Samples.account(5, 1.0), "hi", Mode.FASTEST));
        assertEquals("gpt", result.model());
        assertTrue(result.fallbackUsed());
    }

    @Test
    void routingHandlerThrowsWhenAllModelsDown() {
        List<com.mazen.gateway.domain.model.LlmModel> models = List.of(
                new FakeModel("claude", 0.003, 200, 5).down(),
                new FakeModel("gpt", 0.010, 400, 4).down());
        RoutingHandler handler = new RoutingHandler(() -> models, new RoutingStrategyFactory());
        assertThrows(AllModelsUnavailableException.class,
                () -> handler.handle(Samples.request(Samples.account(5, 1.0), "hi", Mode.BEST)));
    }

    private record MapCache(Map<String, ChatResult> map) implements com.mazen.gateway.domain.port.ResponseCache {

        @Override
        public Optional<ChatResult> get(String key) {
            return Optional.ofNullable(map.get(key));
        }

        @Override
        public void put(String key, ChatResult result) {
            map.put(key, result);
        }
    }
}
