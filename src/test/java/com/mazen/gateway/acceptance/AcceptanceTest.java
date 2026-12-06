package com.mazen.gateway.acceptance;

import com.mazen.gateway.application.UsageTracker;
import com.mazen.gateway.infrastructure.model.ModelRegistry;
import com.mazen.gateway.infrastructure.store.InMemoryAccountStore;
import com.mazen.gateway.infrastructure.store.InMemoryResponseCache;
import com.mazen.gateway.support.MutableClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Duration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "gateway.simulate-latency=false")
@AutoConfigureMockMvc
@Import(AcceptanceTest.ClockConfig.class)
class AcceptanceTest {

    @TestConfiguration
    static class ClockConfig {

        @Bean
        @Primary
        MutableClock testClock() {
            return new MutableClock();
        }
    }

    @Autowired
    MockMvc mvc;
    @Autowired
    MutableClock clock;
    @Autowired
    InMemoryAccountStore accounts;
    @Autowired
    InMemoryResponseCache cache;
    @Autowired
    ModelRegistry registry;
    @Autowired
    UsageTracker tracker;

    @BeforeEach
    void resetState() {
        accounts.reset();
        cache.clear();
        registry.resetAll();
        tracker.reset();
        clock.advance(Duration.ofHours(1));
    }

    private MockHttpServletRequestBuilder chat(String key, String prompt, String mode) {
        MockHttpServletRequestBuilder request = post("/api/v1/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"prompt\":\"" + prompt + "\",\"mode\":\"" + mode + "\"}");
        return key == null ? request : request.header("X-API-Key", key);
    }

    @Test
    void ac1_cheapestUsesLocalMock() throws Exception {
        mvc.perform(chat("key-alice", "Hello", "CHEAPEST"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("local-mock"))
                .andExpect(jsonPath("$.cost").value(0.0));
    }

    @Test
    void ac2_missingOrUnknownKeyIsRejected() throws Exception {
        mvc.perform(chat(null, "Hello", "CHEAPEST"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_API_KEY"));
        mvc.perform(chat("key-nobody", "Hello", "CHEAPEST"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_API_KEY"));
    }

    @Test
    void ac3_sixthRequestInAMinuteIsRateLimited() throws Exception {
        for (int i = 1; i <= 5; i++) {
            mvc.perform(chat("key-alice", "prompt " + i, "CHEAPEST")).andExpect(status().isOk());
        }
        mvc.perform(chat("key-alice", "prompt 6", "CHEAPEST"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("RATE_LIMITED"));
        clock.advance(Duration.ofMinutes(1));
        mvc.perform(chat("key-alice", "prompt 7", "CHEAPEST")).andExpect(status().isOk());
    }

    @Test
    void ac4_samePromptAndModeIsServedFromCache() throws Exception {
        mvc.perform(chat("key-alice", "Hello", "CHEAPEST"))
                .andExpect(jsonPath("$.cached").value(false));
        registry.setUp("local-mock", false);
        registry.setUp("claude-mock", false);
        registry.setUp("gpt-mock", false);
        mvc.perform(chat("key-alice", "Hello", "CHEAPEST"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cached").value(true))
                .andExpect(jsonPath("$.cost").value(0.0));
    }

    @Test
    void ac5_downModelFallsBackToNextOne() throws Exception {
        registry.setUp("claude-mock", false);
        mvc.perform(chat("key-bob", "Hello", "FASTEST"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("gpt-mock"))
                .andExpect(jsonPath("$.fallbackUsed").value(true));
    }

    @Test
    void ac6_allModelsDownGives503() throws Exception {
        registry.setUp("claude-mock", false);
        registry.setUp("gpt-mock", false);
        registry.setUp("local-mock", false);
        mvc.perform(chat("key-bob", "Hello", "FASTEST"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("ALL_MODELS_UNAVAILABLE"));
    }

    @Test
    void ac7_spentBudgetGives402() throws Exception {
        accounts.find("key-alice").orElseThrow().addSpent(1.00);
        mvc.perform(chat("key-alice", "Hello", "CHEAPEST"))
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.code").value("BUDGET_EXCEEDED"));
    }

    @Test
    void ac8_usageShowsTotalsAndSplitPerModel() throws Exception {
        mvc.perform(chat("key-bob", "one", "CHEAPEST")).andExpect(status().isOk());
        mvc.perform(chat("key-bob", "two", "BEST")).andExpect(status().isOk());
        mvc.perform(chat("key-bob", "three", "BEST")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/usage").header("X-API-Key", "key-bob"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requests").value(3))
                .andExpect(jsonPath("$.totalTokens").value(18))
                .andExpect(jsonPath("$.perModel.length()").value(2));
    }

    @Test
    void ac9_emptyPromptGives400() throws Exception {
        mvc.perform(chat("key-bob", "", "CHEAPEST"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }
}
