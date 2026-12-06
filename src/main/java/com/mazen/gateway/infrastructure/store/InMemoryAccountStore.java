package com.mazen.gateway.infrastructure.store;

import com.mazen.gateway.domain.model.Account;
import com.mazen.gateway.domain.port.AccountStore;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryAccountStore implements AccountStore {

    private final Map<String, Account> accounts = new ConcurrentHashMap<>();

    public InMemoryAccountStore() {
        reset();
    }

    @Override
    public Optional<Account> find(String key) {
        if (key == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(accounts.get(key));
    }

    public void reset() {
        accounts.clear();
        seed(new Account("key-alice", "Alice", 5, 1.00));
        seed(new Account("key-bob", "Bob", 20, 5.00));
    }

    private void seed(Account account) {
        accounts.put(account.getKey(), account);
    }
}
