package com.mazen.gateway.domain.chain;

import com.mazen.gateway.domain.error.InvalidApiKeyException;
import com.mazen.gateway.domain.model.Account;
import com.mazen.gateway.domain.model.ChatResult;
import com.mazen.gateway.domain.model.GatewayRequest;
import com.mazen.gateway.domain.port.AccountStore;

public class ApiKeyHandler extends RequestHandler {

    private final AccountStore accounts;

    public ApiKeyHandler(AccountStore accounts) {
        this.accounts = accounts;
    }

    @Override
    public ChatResult handle(GatewayRequest request) {
        if (request.getApiKey() == null) {
            throw new InvalidApiKeyException();
        }
        Account account = accounts.find(request.getApiKey()).orElseThrow(InvalidApiKeyException::new);
        return passOn(request.withAccount(account));
    }
}
