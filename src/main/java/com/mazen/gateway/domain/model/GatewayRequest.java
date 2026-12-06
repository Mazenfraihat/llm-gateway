package com.mazen.gateway.domain.model;

public class GatewayRequest {

    private final String apiKey;
    private final String prompt;
    private final Mode mode;
    private final Account account;

    private GatewayRequest(Builder builder) {
        this.apiKey = builder.apiKey;
        this.prompt = builder.prompt;
        this.mode = builder.mode;
        this.account = builder.account;
    }

    public static Builder builder() {
        return new Builder();
    }

    public GatewayRequest withAccount(Account account) {
        return builder()
                .apiKey(apiKey)
                .prompt(prompt)
                .mode(mode)
                .account(account)
                .build();
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getPrompt() {
        return prompt;
    }

    public Mode getMode() {
        return mode;
    }

    public Account getAccount() {
        return account;
    }

    public static class Builder {

        private String apiKey;
        private String prompt;
        private Mode mode = Mode.CHEAPEST;
        private Account account;

        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        public Builder prompt(String prompt) {
            this.prompt = prompt;
            return this;
        }

        public Builder mode(Mode mode) {
            this.mode = mode;
            return this;
        }

        public Builder account(Account account) {
            this.account = account;
            return this;
        }

        public GatewayRequest build() {
            if (prompt == null || prompt.isBlank()) {
                throw new IllegalArgumentException("prompt must not be blank");
            }
            return new GatewayRequest(this);
        }
    }
}