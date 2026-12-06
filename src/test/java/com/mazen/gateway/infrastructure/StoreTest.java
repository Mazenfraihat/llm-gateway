package com.mazen.gateway.infrastructure;

import com.mazen.gateway.domain.model.Account;
import com.mazen.gateway.domain.model.LlmModel;
import com.mazen.gateway.infrastructure.model.ModelFactory;
import com.mazen.gateway.infrastructure.model.ModelRegistry;
import com.mazen.gateway.infrastructure.store.InMemoryAccountStore;
import com.mazen.gateway.infrastructure.store.InMemoryModelCatalog;
import com.mazen.gateway.infrastructure.store.InMemoryResponseCache;
import com.mazen.gateway.domain.usage.UsageEvent;
import com.mazen.gateway.support.Samples;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StoreTest {

    @Test
    void accountStoreHasSeedAccounts() {
        InMemoryAccountStore store = new InMemoryAccountStore();
        Account alice = store.find("key-alice").orElseThrow();
        assertEquals(5, alice.getRequestsPerMinute());
        assertEquals(1.00, alice.getBudget());
        Account bob = store.find("key-bob").orElseThrow();
        assertEquals(20, bob.getRequestsPerMinute());
        assertEquals(5.00, bob.getBudget());
    }

    @Test
    void accountStoreReturnsEmptyForUnknownOrNullKey() {
        InMemoryAccountStore store = new InMemoryAccountStore();
        assertTrue(store.find("nope").isEmpty());
        assertTrue(store.find(null).isEmpty());
    }

    @Test
    void accountStoreResetRestoresFreshAccounts() {
        InMemoryAccountStore store = new InMemoryAccountStore();
        store.find("key-alice").orElseThrow().addSpent(1.0);
        store.reset();
        assertEquals(0.0, store.find("key-alice").orElseThrow().getSpent());
    }

    @Test
    void responseCacheStoresAndClears() {
        InMemoryResponseCache cache = new InMemoryResponseCache();
        assertTrue(cache.get("k").isEmpty());
        cache.put("k", Samples.result());
        assertEquals(Samples.result(), cache.get("k").orElseThrow());
        cache.clear();
        assertTrue(cache.get("k").isEmpty());
    }

    @Test
    void catalogReturnsAllModelsFromFactory() {
        InMemoryModelCatalog catalog = new InMemoryModelCatalog(new ModelFactory(new ModelRegistry(), false));
        assertEquals(3, catalog.all().size());
        assertTrue(catalog.all().stream().map(LlmModel::name).toList().contains("gpt-mock"));
    }

    @Test
    void usageLoggerHandlesEventWithoutError() {
        assertDoesNotThrow(() -> new UsageLogger().onUsage(new UsageEvent("k", Samples.result())));
    }
}
