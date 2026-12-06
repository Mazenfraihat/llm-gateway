package com.mazen.gateway.application;

import com.mazen.gateway.domain.error.InvalidApiKeyException;
import com.mazen.gateway.domain.model.Account;
import com.mazen.gateway.domain.port.AccountStore;
import org.springframework.stereotype.Service;

@Service
public class UsageService {

    private final AccountStore accounts;
    private final UsageTracker tracker;

    public UsageService(AccountStore accounts, UsageTracker tracker) {
        this.accounts = accounts;
        this.tracker = tracker;
    }

    public UsageSummary usageFor(String apiKey) {
        Account account = accounts.find(apiKey).orElseThrow(InvalidApiKeyException::new);
        return tracker.summaryFor(apiKey, account.getBudget());
    }
}
