package com.mazen.gateway.infrastructure;

import com.mazen.gateway.domain.model.ModelResult;
import com.mazen.gateway.infrastructure.adapter.ClaudeAdapter;
import com.mazen.gateway.infrastructure.adapter.GptAdapter;
import com.mazen.gateway.infrastructure.adapter.LocalAdapter;
import com.mazen.gateway.infrastructure.client.ClaudeMockClient;
import com.mazen.gateway.infrastructure.client.GptMockClient;
import com.mazen.gateway.infrastructure.client.LocalMockClient;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientAndAdapterTest {

    @Test
    void claudeClientSendMessageEchoesWithModelName() {
        assertEquals("[claude-mock] hi", new ClaudeMockClient(200, false).sendMessage("hi"));
    }

    @Test
    void gptClientCreateCompletionEchoesWithModelName() {
        assertEquals("[gpt-mock] hi", new GptMockClient(400, false).createCompletion("hi"));
    }

    @Test
    void localClientRunEchoesWithModelName() {
        assertEquals("[local-mock] hi", new LocalMockClient(900, false).run("hi"));
    }

    @Test
    void clientSleepsOnlyWhenSimulatingLatency() {
        long start = System.nanoTime();
        new LocalMockClient(300, false).run("hi");
        long fastMs = (System.nanoTime() - start) / 1_000_000;
        start = System.nanoTime();
        new LocalMockClient(100, true).run("hi");
        long slowMs = (System.nanoTime() - start) / 1_000_000;
        assertTrue(fastMs < 100);
        assertTrue(slowMs >= 90);
    }

    @Test
    void claudeAdapterWrapsClientAndExposesMetadata() {
        ClaudeAdapter adapter = new ClaudeAdapter(new ClaudeMockClient(200, false), 0.003, 200, 5);
        assertEquals("claude-mock", adapter.name());
        assertEquals(0.003, adapter.costPer1k());
        assertEquals(200, adapter.latencyMs());
        assertEquals(5, adapter.quality());
        ModelResult result = adapter.complete("hi");
        assertEquals("[claude-mock] hi", result.answer());
        assertEquals("claude-mock", result.model());
    }

    @Test
    void gptAdapterWrapsClientAndExposesMetadata() {
        GptAdapter adapter = new GptAdapter(new GptMockClient(400, false), 0.010, 400, 4);
        assertEquals("gpt-mock", adapter.name());
        assertEquals(0.010, adapter.costPer1k());
        assertEquals(400, adapter.latencyMs());
        assertEquals(4, adapter.quality());
        assertEquals("[gpt-mock] hi", adapter.complete("hi").answer());
    }

    @Test
    void localAdapterWrapsClientAndExposesMetadata() {
        LocalAdapter adapter = new LocalAdapter(new LocalMockClient(900, false), 0.0, 900, 2);
        assertEquals("local-mock", adapter.name());
        assertEquals(0.0, adapter.costPer1k());
        assertEquals(900, adapter.latencyMs());
        assertEquals(2, adapter.quality());
        assertEquals("[local-mock] hi", adapter.complete("hi").answer());
    }
}
