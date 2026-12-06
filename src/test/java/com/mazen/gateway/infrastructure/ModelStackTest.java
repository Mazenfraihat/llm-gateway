package com.mazen.gateway.infrastructure;

import com.mazen.gateway.domain.error.ModelNotFoundException;
import com.mazen.gateway.domain.error.ModelUnavailableException;
import com.mazen.gateway.domain.model.LlmModel;
import com.mazen.gateway.domain.model.ModelResult;
import com.mazen.gateway.infrastructure.model.AvailabilityProxy;
import com.mazen.gateway.infrastructure.model.MeteredModel;
import com.mazen.gateway.infrastructure.model.ModelFactory;
import com.mazen.gateway.infrastructure.model.ModelRegistry;
import com.mazen.gateway.support.FakeModel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelStackTest {

    @Test
    void meteredModelFillsTokensAndCost() {
        MeteredModel metered = new MeteredModel(new RawModel("m", 0.010));
        ModelResult result = metered.complete("12345");
        assertEquals(2, result.promptTokens());
        assertEquals("[m] 12345".length() / 4 + 1, result.answerTokens());
        double expected = (result.promptTokens() + result.answerTokens()) / 1000.0 * 0.010;
        assertEquals(expected, result.cost(), 1e-12);
    }

    @Test
    void meteredModelRoundsTokensUp() {
        MeteredModel metered = new MeteredModel(new RawModel("m", 0.0));
        assertEquals(1, metered.complete("a").promptTokens());
        assertEquals(1, metered.complete("abcd").promptTokens());
        assertEquals(2, metered.complete("abcde").promptTokens());
    }

    @Test
    void meteredModelDelegatesMetadata() {
        MeteredModel metered = new MeteredModel(new FakeModel("f", 0.5, 123, 3));
        assertEquals("f", metered.name());
        assertEquals(0.5, metered.costPer1k());
        assertEquals(123, metered.latencyMs());
        assertEquals(3, metered.quality());
    }

    @Test
    void proxyDelegatesWhenModelIsUp() {
        ModelRegistry registry = new ModelRegistry();
        registry.register("f");
        AvailabilityProxy proxy = new AvailabilityProxy(new FakeModel("f", 0.5, 123, 3), registry);
        assertEquals("[f] hi", proxy.complete("hi").answer());
    }

    @Test
    void proxyThrowsWhenModelIsDown() {
        ModelRegistry registry = new ModelRegistry();
        registry.register("f");
        registry.setUp("f", false);
        AvailabilityProxy proxy = new AvailabilityProxy(new FakeModel("f", 0.5, 123, 3), registry);
        assertThrows(ModelUnavailableException.class, () -> proxy.complete("hi"));
    }

    @Test
    void proxyDelegatesMetadata() {
        AvailabilityProxy proxy = new AvailabilityProxy(new FakeModel("f", 0.5, 123, 3), new ModelRegistry());
        assertEquals("f", proxy.name());
        assertEquals(0.5, proxy.costPer1k());
        assertEquals(123, proxy.latencyMs());
        assertEquals(3, proxy.quality());
    }

    @Test
    void registryTracksUpAndDown() {
        ModelRegistry registry = new ModelRegistry();
        registry.register("a");
        assertTrue(registry.isUp("a"));
        registry.setUp("a", false);
        assertFalse(registry.isUp("a"));
        registry.resetAll();
        assertTrue(registry.isUp("a"));
    }

    @Test
    void registryRegisterDoesNotResetExistingStatus() {
        ModelRegistry registry = new ModelRegistry();
        registry.register("a");
        registry.setUp("a", false);
        registry.register("a");
        assertFalse(registry.isUp("a"));
    }

    @Test
    void registryThrowsForUnknownModel() {
        ModelRegistry registry = new ModelRegistry();
        assertThrows(ModelNotFoundException.class, () -> registry.isUp("nope"));
        assertThrows(ModelNotFoundException.class, () -> registry.setUp("nope", true));
    }

    @Test
    void factoryBuildsThreeSeededModelsAndRegistersThem() {
        ModelRegistry registry = new ModelRegistry();
        List<LlmModel> models = new ModelFactory(registry, false).createAll();
        assertEquals(List.of("claude-mock", "gpt-mock", "local-mock"), models.stream().map(LlmModel::name).toList());
        assertEquals(List.of(0.003, 0.010, 0.000), models.stream().map(LlmModel::costPer1k).toList());
        assertEquals(List.of(200, 400, 900), models.stream().map(LlmModel::latencyMs).toList());
        assertEquals(List.of(5, 4, 2), models.stream().map(LlmModel::quality).toList());
        models.forEach(m -> assertTrue(registry.isUp(m.name())));
    }

    @Test
    void factoryStackIsProxyOverMeteredOverAdapter() {
        ModelRegistry registry = new ModelRegistry();
        LlmModel claude = new ModelFactory(registry, false).createAll().getFirst();
        assertInstanceOf(AvailabilityProxy.class, claude);
        ModelResult result = claude.complete("Hello");
        assertEquals("[claude-mock] Hello", result.answer());
        assertEquals(2, result.promptTokens());
        assertTrue(result.cost() > 0);
        registry.setUp("claude-mock", false);
        assertThrows(ModelUnavailableException.class, () -> claude.complete("Hello"));
    }

    private record RawModel(String name, double costPer1k) implements LlmModel {

        @Override
        public int latencyMs() {
            return 0;
        }

        @Override
        public int quality() {
            return 1;
        }

        @Override
        public ModelResult complete(String prompt) {
            return new ModelResult(name, "[" + name + "] " + prompt, 0, 0, 0);
        }
    }
}
