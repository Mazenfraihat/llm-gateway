package com.mazen.gateway.domain.port;

import com.mazen.gateway.domain.model.Account;

import java.util.Optional;

public interface AccountStore {

    Optional<Account> find(String key);
}
