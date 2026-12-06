package com.mazen.gateway.application;

import com.mazen.gateway.domain.error.InvalidApiKeyException;
import com.mazen.gateway.domain.error.ModelNotFoundException;
import com.mazen.gateway.domain.model.ChatResult;
import com.mazen.gateway.domain.model.Mode;
import com.mazen.gateway.domain.chain.RequestHandler;
import com.mazen.gateway.domain.usage.UsageEvent;
import com.mazen.gateway.domain.usage.UsagePublisher;
import com.mazen.gateway.infrastructure.model.ModelFactory;
import com.mazen.gateway.infrastructure.model.ModelRegistry;
import com.mazen.gateway.infrastructure.store.InMemoryAccountStore;
import com.mazen.gateway.infrastructure.store.InMemoryModelCatalog;
import com.mazen.gateway.support.Samples;
import com.mazen.gateway.support.StubHandler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationTest {

    private final InMemoryAccountStore accounts = new InMemoryAccountStore();

    @Test
    void chatServiceRunsChainAndPublishesEvent() {
        RequestHandler chain = new StubHandler(Samples.result());
        UsagePublisher publisher = new UsagePublisher();
        List<UsageEvent> events = new ArrayList<>();
        publisher.subscribe(events::add);
        ChatResult result = new ChatService(chain, publisher).chat("key-bob", "hi", Mode.BEST);
        assertEquals(Samples.result(), result);
        assertEquals(1, events.size());
        assertEquals("key-bob", events.getFirst().apiKey());
    }

    @Test
    void chatServiceRejectsBlankPrompt() {
        ChatService service = new ChatService(new StubHandler(Samples.result()), new UsagePublisher());
        assertThrows(IllegalArgumentException.class, () -> service.chat("key-bob", " ", Mode.BEST));
    }

    @Test
    void trackerTotalsPerKeyAndModelAndAddsSpent() {
        UsageTracker tracker = new UsageTracker(accounts);
        tracker.onUsage(new UsageEvent("key-bob", new ChatResult("a", "m1", 2, 3, 0.5, false, false)));
        tracker.onUsage(new UsageEvent("key-bob", new ChatResult("a", "m2", 1, 1, 0.25, false, false)));
        tracker.onUsage(new UsageEvent("key-bob", new ChatResult("a", "m1", 2, 3, 0.0, true, false)));
        UsageSummary summary = tracker.summaryFor("key-bob", 5.0);
        assertEquals(3, summary.requests());
        assertEquals(7, summary.totalTokens());
        assertEquals(0.75, summary.totalCost(), 1e-12);
        assertEquals(2, summary.perModel().size());
        assertEquals(0.75, accounts.find("key-bob").orElseThrow().getSpent(), 1e-12);
    }

    @Test
    void trackerSummaryIsEmptyForUnusedKeyAndResetClears() {
        UsageTracker tracker = new UsageTracker(accounts);
        assertEquals(0, tracker.summaryFor("key-bob", 5.0).requests());
        tracker.onUsage(new UsageEvent("key-bob", Samples.result()));
        tracker.reset();
        assertEquals(0, tracker.summaryFor("key-bob", 5.0).requests());
    }

    @Test
    void usageServiceReturnsSummaryWithBudget() {
        UsageTracker tracker = new UsageTracker(accounts);
        UsageSummary summary = new UsageService(accounts, tracker).usageFor("key-alice");
        assertEquals("key-alice", summary.apiKey());
        assertEquals(1.0, summary.budget());
    }

    @Test
    void usageServiceRejectsUnknownKey() {
        UsageService service = new UsageService(accounts, new UsageTracker(accounts));
        assertThrows(InvalidApiKeyException.class, () -> service.usageFor("nope"));
        assertThrows(InvalidApiKeyException.class, () -> service.usageFor(null));
    }

    @Test
    void modelAdminListsAndUpdatesStatus() {
        ModelRegistry registry = new ModelRegistry();
        ModelAdminService service = new ModelAdminService(new InMemoryModelCatalog(new ModelFactory(registry, false)), registry);
        assertEquals(3, service.listModels().size());
        assertTrue(service.listModels().stream().allMatch(ModelStatus::up));
        ModelStatus updated = service.setStatus("gpt-mock", false);
        assertEquals("gpt-mock", updated.name());
        assertFalse(updated.up());
        assertThrows(ModelNotFoundException.class, () -> service.setStatus("nope", false));
    }
}
