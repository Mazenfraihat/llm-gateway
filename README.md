# LLM Gateway

The LLM Gateway is one REST API in front of several AI models. It checks the caller's API key, limits requests per minute, stops callers who have used up their budget, returns cached answers for repeated prompts, routes each prompt to the cheapest, fastest or best model, falls back to the next model when one is down, and tracks tokens and cost per key and per model. It runs as a single Spring Boot application with all data kept in memory, and the models are mocks, so no real AI provider is needed.

## Tech stack

- Java 25
- Spring Boot 4.2.0 (Spring MVC, Bean Validation)
- Maven (wrapper included)
- JUnit 5 with Spring MockMvc

## Setup

Prerequisites: JDK 25 and Git. Maven is not needed, the wrapper is included.

```bash
git clone https://github.com/Mazenfraihat/llm-gateway.git
cd llm-gateway
./mvnw clean test
./mvnw spring-boot:run
```

The app listens on http://localhost:8080. Mock models simulate their latency by default (`gateway.simulate-latency: true` in `src/main/resources/application.yml`).

## Seed data

API keys

| Key | Owner | Requests per minute | Budget |
|-----|-------|---------------------|--------|
| key-alice | Alice | 5 | $1.00 |
| key-bob | Bob | 20 | $5.00 |

Models (mock)

| Model | Cost per 1K tokens | Latency | Quality (1-5) |
|-------|--------------------|---------|---------------|
| claude-mock | $0.003 | 200 ms | 5 |
| gpt-mock | $0.010 | 400 ms | 4 |
| local-mock | $0.000 | 900 ms | 2 |

Routing: CHEAPEST picks the lowest cost, FASTEST the lowest latency, BEST the highest quality. The fallback order is the same ranking, skipping models that are down. Tokens = prompt characters / 4 (rounded up) + answer characters / 4 (rounded up).

## API

Full contract: [docs/openapi.yaml](docs/openapi.yaml)

| Method | Path | Purpose | Error codes |
|--------|------|---------|-------------|
| POST | /api/v1/chat | Send a prompt with a mode (CHEAPEST, FASTEST, BEST). Header `X-API-Key` | 400 INVALID_REQUEST, 401 INVALID_API_KEY, 402 BUDGET_EXCEEDED, 429 RATE_LIMITED, 503 ALL_MODELS_UNAVAILABLE |
| GET | /api/v1/usage | Requests, tokens and cost for the caller's key, split per model. Header `X-API-Key` | 401 INVALID_API_KEY |
| GET | /api/v1/models | List models and whether each one is up | none |
| POST | /api/v1/admin/models/{name}/status | Mark a model up or down with `{"up": false}` | 400 INVALID_REQUEST, 404 MODEL_NOT_FOUND |

Every error body has the form `{"code": "...", "message": "..."}`.

## Examples

List the models:

```bash
curl http://localhost:8080/api/v1/models
```

Send a prompt (answered by local-mock, cost 0):

```bash
curl -X POST http://localhost:8080/api/v1/chat \
  -H "Content-Type: application/json" -H "X-API-Key: key-alice" \
  -d '{"prompt":"Hello","mode":"CHEAPEST"}'
```

Send the same prompt again (returned from the cache, `"cached":true`, no model call):

```bash
curl -X POST http://localhost:8080/api/v1/chat \
  -H "Content-Type: application/json" -H "X-API-Key: key-alice" \
  -d '{"prompt":"Hello","mode":"CHEAPEST"}'
```

View usage:

```bash
curl http://localhost:8080/api/v1/usage -H "X-API-Key: key-alice"
```

Use a wrong key (401 INVALID_API_KEY):

```bash
curl -i -X POST http://localhost:8080/api/v1/chat \
  -H "Content-Type: application/json" -H "X-API-Key: wrong-key" \
  -d '{"prompt":"Hello","mode":"CHEAPEST"}'
```

## Architecture

Dependencies point inward: `web -> application -> domain <- infrastructure`.

| Layer | Package | What it holds |
|-------|---------|---------------|
| Web | `com.mazen.gateway.web` | Controllers, request and response DTOs with validation, `ApiExceptionHandler` |
| Application | `com.mazen.gateway.application` | `ChatService` (facade), `UsageService`, `UsageTracker`, `ModelAdminService` |
| Domain | `com.mazen.gateway.domain` | Plain Java: models, the handler chain, routing strategies, ports (`AccountStore`, `ResponseCache`, `ModelCatalog`), usage events, exceptions. No Spring annotations |
| Infrastructure | `com.mazen.gateway.infrastructure` | Mock vendor clients, adapters, decorator and proxy, `ModelRegistry`, `ModelFactory`, in-memory stores, `UsageLogger`, `GatewayConfig` |

## Design patterns

| Pattern | Class(es) | Why it is used |
|---------|-----------|----------------|
| Builder | `GatewayRequest.Builder` | Builds a request with optional fields and rejects a blank prompt in one place |
| Chain of Responsibility | `RequestHandler`, `ApiKeyHandler`, `RateLimitHandler`, `BudgetHandler`, `CacheHandler`, `RoutingHandler` | Each check is its own class, and the order is set in `GatewayConfig` |
| Strategy | `RoutingStrategy`, `CheapestStrategy`, `FastestStrategy`, `BestQualityStrategy` | The way models are ranked can change without touching the routing handler |
| Factory | `RoutingStrategyFactory`, `ModelFactory` | One place picks the strategy for a mode and builds each model stack |
| Adapter | `ClaudeAdapter`, `GptAdapter`, `LocalAdapter` | Vendor clients have different method names, adapters give them the one `LlmModel` interface |
| Decorator | `MeteredModel` | Adds token and cost calculation to any model without changing it |
| Proxy | `AvailabilityProxy` | Controls access to a model and throws when it is marked down |
| Singleton | `ModelRegistry` | One Spring-managed bean holds the up or down state of every model |
| Observer | `UsagePublisher`, `UsageListener`, `UsageTracker`, `UsageLogger` | Usage tracking and logging react to events without `ChatService` knowing about them |
| Facade | `ChatService` | One method hides building the request, running the chain and publishing usage |

## Testing

- Unit tests (65 plus 1 context-load test) cover every domain, application and infrastructure class, including each pattern.
- Acceptance tests (9) are in `AcceptanceTest`, one method per acceptance criterion AC-1 to AC-9, using `@SpringBootTest` and MockMvc. AC-3 uses a controllable clock, and latency simulation is off.
- Total: 75 tests.

```bash
./mvnw clean test
```

## Docs

![Use case diagram](docs/images/use-case-diagram.png)

![Class diagram](docs/images/class-diagram.png)

![Sequence diagram](docs/images/sequence-diagram.png)

- [Context, requirements and use cases](docs/01-context-and-use-cases.md)
- [Use case diagram](docs/use-case-diagram.puml)
- [Class diagram](docs/class-diagram.puml)
- [Sequence diagram](docs/sequence-diagram.puml)
- [OpenAPI contract](docs/openapi.yaml)
- [Prompts used with Claude Code](docs/prompts.md)
- [Refactoring summary](docs/refactoring.md)

Video: https://youtu.be/VEWCxfhH6o8
