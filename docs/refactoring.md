# Refactoring summary (Step 6)

Tag `before-refactor` marks the code before these changes. Behavior is unchanged: all 75 tests pass.

| # | Smell | File | Before | After | Why it is better |
|---|-------|------|--------|-------|------------------|
| 1 | Magic numbers | `infrastructure/model/MeteredModel.java` | `(text.length() + 3) / 4` and `/ 1000.0` | Constants `CHARS_PER_TOKEN`, `TOKENS_PER_PRICE_UNIT`, plus `costFor(tokens)` | The pricing rule is named, so one change fixes it everywhere |
| 2 | Parallel maps, long method | `domain/chain/RateLimitHandler.java` | Two maps (`windowStart`, `counts`) edited in one method | Small `Window` class, `currentWindow(key)`, `registerRequest` only checks and counts | One map, one concept per method, and `hasEnded` names the intent |
| 3 | Vague constant name | `domain/chain/RateLimitHandler.java` | `WINDOW` | `RATE_LIMIT_WINDOW` | The name says what the window is for. It was already a constant, not a magic 60 |
| 4 | Duplicated code | `web/ApiExceptionHandler.java` | `ResponseEntity.status(...).body(new ApiError(...))` written in 2 places, `"INVALID_REQUEST"` inline | One `respond(status, code, message)` and an `INVALID_REQUEST` constant | The error format is built in one place |
| 5 | Duplicated code | `web/ChatController.java`, `web/UsageController.java` | `"X-API-Key"` string typed twice | `ApiHeaders.API_KEY` | One source for the header name |
| 6 | Duplicated code | `ClaudeMockClient`, `GptMockClient`, `LocalMockClient` | Same sleep, interrupt handling and `"[name] " + text` in 3 classes | `MockVendorClient.reply(text)`. Each client keeps only its own method name | The vendor-specific method names stay different, the shared code lives once |
| 7 | Duplicated code | `ClaudeAdapter`, `GptAdapter`, `LocalAdapter` | Four metadata getters and `complete` copied 3 times | `MockModelAdapter` base with `callVendor(prompt)` | An adapter is now about 10 lines and only knows its client |
| 8 | Duplicated code | `MeteredModel`, `AvailabilityProxy` | Same four delegating getters in both | `ModelDecorator` base class | A new decorator only writes `complete` |
| 9 | Magic numbers | `infrastructure/model/ModelFactory.java` | `0.003, 200, 5` and so on inline | Named constants per model | The seed table is readable |
| 10 | Unclear names, repeated puts | `infrastructure/store/InMemoryAccountStore.java` | `accounts.put("key-alice", new Account("key-alice", ...))` repeats the key | `seed(account)` uses `account.getKey()` | The key cannot get out of sync with the account |
| 11 | Unclear names | `application/UsageTracker.java` | Lambda params `k`, `m`, `t` | `key`, `model`, `modelTotals` | Names say what the value is |

Not changed on purpose: `UsageTracker` both totals usage and charges the account. Prompt 3 asks for both, and splitting it would change the design in `class-diagram.puml`.

## Biggest changes

### 1. Three adapters share one base class

Before:
```java
public class ClaudeAdapter implements LlmModel {
    private final ClaudeMockClient client;
    private final double costPer1k;
    private final int latencyMs;
    private final int quality;
    public String name() { return "claude-mock"; }
    public double costPer1k() { return costPer1k; }
    public int latencyMs() { return latencyMs; }
    public int quality() { return quality; }
    public ModelResult complete(String prompt) {
        return new ModelResult(name(), client.sendMessage(prompt), 0, 0, 0.0);
    }
}
```
After:
```java
public class ClaudeAdapter extends MockModelAdapter {
    private final ClaudeMockClient client;

    public ClaudeAdapter(ClaudeMockClient client, double costPer1k, int latencyMs, int quality) {
        super(ClaudeMockClient.MODEL_NAME, costPer1k, latencyMs, quality);
        this.client = client;
    }

    protected String callVendor(String prompt) {
        return client.sendMessage(prompt);
    }
}
```

### 2. Rate limiter uses one `Window` object

Before:
```java
Instant start = windowStart.get(key);
if (start == null || !now.isBefore(start.plus(WINDOW))) {
    windowStart.put(key, now);
    counts.put(key, 0);
}
if (counts.get(key) >= limit) {
    throw new RateLimitedException(limit);
}
counts.merge(key, 1, Integer::sum);
```
After:
```java
Window window = currentWindow(key);
if (window.requests >= limit) {
    throw new RateLimitedException(limit);
}
window.requests++;
```

### 3. One place builds error responses

Before:
```java
return ResponseEntity.status(e.getStatus()).body(new ApiError(e.getCode(), e.getMessage()));
...
return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiError("INVALID_REQUEST", message));
```
After:
```java
return respond(e.getStatus(), e.getCode(), e.getMessage());
return respond(HttpStatus.BAD_REQUEST.value(), INVALID_REQUEST, message);

private ResponseEntity<ApiError> respond(int status, String code, String message) {
    return ResponseEntity.status(status).body(new ApiError(code, message));
}
```
