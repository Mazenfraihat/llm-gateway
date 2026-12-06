package com.mazen.gateway.web;

import com.mazen.gateway.application.ModelUsage;
import com.mazen.gateway.application.UsageSummary;

import java.util.List;

public record UsageResponse(String apiKey, int requests, int totalTokens, double totalCost,
                            double budget, List<ModelUsage> perModel) {

    public static UsageResponse from(UsageSummary summary) {
        return new UsageResponse(summary.apiKey(), summary.requests(), summary.totalTokens(),
                summary.totalCost(), summary.budget(), summary.perModel());
    }
}
