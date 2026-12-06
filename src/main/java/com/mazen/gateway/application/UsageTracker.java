package com.mazen.gateway.application;

import com.mazen.gateway.domain.port.AccountStore;
import com.mazen.gateway.domain.usage.UsageEvent;
import com.mazen.gateway.domain.usage.UsageListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class UsageTracker implements UsageListener {

    private static class Totals {
        int requests;
        int tokens;
        double cost;
    }

    private final AccountStore accounts;
    private final Map<String, Totals> perKey = new HashMap<>();
    private final Map<String, Map<String, Totals>> perKeyAndModel = new HashMap<>();

    public UsageTracker(AccountStore accounts) {
        this.accounts = accounts;
    }

    @Override
    public synchronized void onUsage(UsageEvent event) {
        int tokens = event.result().cached() ? 0 : event.result().totalTokens();
        double cost = event.result().cost();
        add(perKey.computeIfAbsent(event.apiKey(), key -> new Totals()), tokens, cost);
        Map<String, Totals> models = perKeyAndModel.computeIfAbsent(event.apiKey(), key -> new HashMap<>());
        add(models.computeIfAbsent(event.result().model(), model -> new Totals()), tokens, cost);
        accounts.find(event.apiKey()).ifPresent(account -> account.addSpent(cost));
    }

    public synchronized UsageSummary summaryFor(String apiKey, double budget) {
        Totals totals = perKey.getOrDefault(apiKey, new Totals());
        List<ModelUsage> models = new ArrayList<>();
        perKeyAndModel.getOrDefault(apiKey, Map.of()).forEach((model, modelTotals) ->
                models.add(new ModelUsage(model, modelTotals.requests, modelTotals.tokens, modelTotals.cost)));
        return new UsageSummary(apiKey, totals.requests, totals.tokens, totals.cost, budget, models);
    }

    public synchronized void reset() {
        perKey.clear();
        perKeyAndModel.clear();
    }

    private void add(Totals totals, int tokens, double cost) {
        totals.requests++;
        totals.tokens += tokens;
        totals.cost += cost;
    }
}
