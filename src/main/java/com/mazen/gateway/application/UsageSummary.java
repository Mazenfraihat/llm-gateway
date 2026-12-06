package com.mazen.gateway.application;

import java.util.List;

public record UsageSummary(String apiKey, int requests, int totalTokens, double totalCost,
                           double budget, List<ModelUsage> perModel) {
}
