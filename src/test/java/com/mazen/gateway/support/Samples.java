package com.mazen.gateway.support;

import com.mazen.gateway.domain.model.Account;
import com.mazen.gateway.domain.model.ChatResult;
import com.mazen.gateway.domain.model.GatewayRequest;
import com.mazen.gateway.domain.model.LlmModel;
import com.mazen.gateway.domain.model.Mode;

import java.util.List;

public class Samples {

    public static Account account(int perMinute, double budget) {
        return new Account("key-test", "Test", perMinute, budget);
    }

    public static GatewayRequest request(Account account, String prompt, Mode mode) {
        return GatewayRequest.builder().apiKey("key-test").prompt(prompt).mode(mode).account(account).build();
    }

    public static ChatResult result() {
        return new ChatResult("[m] hi", "m", 1, 2, 0.5, false, false);
    }

    public static List<LlmModel> threeModels() {
        return List.of(
                new FakeModel("claude", 0.003, 200, 5),
                new FakeModel("gpt", 0.010, 400, 4),
                new FakeModel("local", 0.000, 900, 2));
    }
}
