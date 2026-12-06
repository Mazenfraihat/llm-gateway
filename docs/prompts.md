# Prompts

## Prompt 1 — Domain layer
Using my design files (use cases, class diagram, sequence diagram, OpenAPI) for the LLM Gateway,
generate the DOMAIN layer in package com.mazen.gateway.domain, Java 25, Spring Boot 4.

Rules:
- Plain Java only: no Spring annotations in the domain.
- Mode enum, Account, GatewayRequest with a static nested Builder, ModelResult, ChatResult
  (answer, model, promptTokens, answerTokens, cost, cached, fallbackUsed).
- LlmModel interface (name, costPer1k, latencyMs, quality, complete).
- Chain of Responsibility: abstract RequestHandler with setNext/handle, and ApiKeyHandler,
  RateLimitHandler (per-key fixed one-minute window, uses java.time.Clock so tests can control time),
  BudgetHandler, CacheHandler (key = mode + prompt), RoutingHandler (tries ranked models,
  sets fallbackUsed when the first choice was down).
- Strategy: RoutingStrategy with CheapestStrategy, FastestStrategy, BestQualityStrategy;
  RoutingStrategyFactory.forMode(mode).
- Ports: AccountStore, ResponseCache, ModelCatalog (returns all models).
- Observer: UsageEvent, UsageListener, UsagePublisher.
- Exceptions with an error code and HTTP status: InvalidApiKeyException (401),
  RateLimitedException (429), BudgetExceededException (402), ModelUnavailableException,
  AllModelsUnavailableException (503).
- Keep the code simple, classroom style, no comments.

## Prompt 2 — Infrastructure layer
Package com.mazen.gateway.infrastructure.
- Fake vendor clients with DIFFERENT method names: ClaudeMockClient.sendMessage(text),
  GptMockClient.createCompletion(input), LocalMockClient.run(prompt). Each returns "[model-name] " + prompt.
  Only Thread.sleep(latency) when property gateway.simulate-latency is true.
- Adapter: ClaudeAdapter, GptAdapter, LocalAdapter implement LlmModel and wrap those clients.
- Decorator: MeteredModel wraps any LlmModel and fills tokens and cost:
  tokens = ceil(promptChars/4) + ceil(answerChars/4), cost = tokens / 1000 * costPer1k.
- Proxy: AvailabilityProxy wraps any LlmModel and throws ModelUnavailableException if ModelRegistry says it is down.
- Singleton: ModelRegistry Spring bean, up/down per model name, throws ModelNotFoundException (404, MODEL_NOT_FOUND) for unknown names.
- Factory: ModelFactory builds each stack AvailabilityProxy(MeteredModel(Adapter(Client))) using the seed table
  (claude-mock 0.003/200ms/5, gpt-mock 0.010/400ms/4, local-mock 0.000/900ms/2).
- InMemoryModelCatalog, InMemoryAccountStore (seed key-alice 5/min $1.00, key-bob 20/min $5.00),
  InMemoryResponseCache, UsageLogger (UsageListener that logs with SLF4J).
- GatewayConfig @Configuration: beans for Clock, RoutingStrategyFactory, UsagePublisher, and the chain
  ApiKey -> RateLimit -> Budget -> Cache -> Routing exposed as one RequestHandler bean. Compile.

## Prompt 3 — Application layer
Package com.mazen.gateway.application.
- Facade: ChatService.chat(apiKey, prompt, mode) builds the GatewayRequest with its Builder, runs the chain,
  publishes a UsageEvent, returns ChatResult.
- UsageTracker implements UsageListener: totals per key (requests, tokens, cost) and per model,
  and adds the cost to the Account's spent amount.
- UsageService.usageFor(apiKey) returns a UsageSummary (unknown key -> InvalidApiKeyException).
- ModelAdminService: list models with their status, set a model up or down.
- Subscribe UsageTracker and UsageLogger to the UsagePublisher at startup. Compile.

## Prompt 4 — Web layer
Package com.mazen.gateway.web, matching docs/openapi.yaml exactly.
- ChatController POST /api/v1/chat, UsageController GET /api/v1/usage, ModelAdminController
  GET /api/v1/models and POST /api/v1/admin/models/{name}/status.
- X-API-Key header (missing -> 401 INVALID_API_KEY). DTOs with validation: prompt @NotBlank, mode @NotNull.
- ApiExceptionHandler (@RestControllerAdvice): GatewayException -> its status + {code, message};
  validation or bad JSON -> 400 INVALID_REQUEST.
- Replace application.properties with application.yml (gateway.simulate-latency: true).
- Compile, start the app, and show me curl commands for every endpoint and every error code.

## Prompt 5 — Tests (JUnit 5)
- Unit tests for every domain and infrastructure class, at least one test per public method,
  including each pattern: Builder, every handler in the chain, each strategy, the factory, adapters,
  MeteredModel, AvailabilityProxy, UsagePublisher.
- Acceptance tests AC-1 to AC-9 from docs/01-context-and-use-cases.md with @SpringBootTest and MockMvc,
  one test method per AC named like ac1_cheapestUsesLocalMock. Use a controllable Clock for AC-3
  and reset state between tests. gateway.simulate-latency false in tests.
- Run ./mvnw test until everything passes and show me the summary.

## Prompt 6 - Refactor
Step 6 - Refactor. First run: git tag before-refactor
Then review all code in src/main for Clean Code smells: magic numbers (like the 4 chars per token and the 60 second window), long methods, duplicated code (especially error responses in ApiExceptionHandler), unclear names, and classes doing more than one job. List each smell with file and line, then fix them without changing behavior. No code comments. Run ./mvnw clean test after the fixes and keep all 75 tests passing.
Then create docs/refactoring.md with: a table (smell, file, before, after, why it is better), and 3 short before/after code snippets for the biggest changes.
Append this prompt to docs/prompts.md as "Prompt 6 - Refactor".
Commit with message "step 6: refactor for clean code + refactoring summary". Do not push.

## Prompt 7 - README
Step 7 - README. Run git log --oneline -5 and confirm the step 6 commit exists. Then create README.md at the project root with:
1. Title and one-paragraph summary of the LLM Gateway
2. Tech stack (Java 25, Spring Boot 4.2.0, Maven, JUnit 5)
3. Setup: prerequisites, clone, ./mvnw clean test, ./mvnw spring-boot:run, port 8080
4. Seed data: key-alice and key-bob with limits and budgets, the 3 mock models with cost/latency/quality
5. API table: method, path, purpose, error codes. Link docs/openapi.yaml
6. 5 copy-paste curl examples (models, chat, cached chat, usage, bad key)
7. Architecture: the 4 layers and what each holds
8. Design patterns table: pattern, class(es), why it is used (all 10)
9. Testing: unit vs acceptance, how to run, total count
10. Docs index linking docs/01-context-and-use-cases.md, the 3 puml diagrams, openapi.yaml, prompts.md, refactoring.md
11. Video: placeholder line "Video: TBD"
No emojis. Append this prompt to docs/prompts.md as "Prompt 7 - README". Commit "step 7: README with setup, API, patterns". Do not push.

## Prompt 8 - Docs fixes
Step 8 - Final docs fixes.
1. In README.md replace <repository-url> with https://github.com/Mazenfraihat/llm-gateway.git
2. Update docs/class-diagram.puml to match the refactored code: add MockModelAdapter (abstract, ClaudeAdapter/GptAdapter/LocalAdapter extend it), ModelDecorator (abstract, MeteredModel/AvailabilityProxy extend it), MockVendorClient (abstract, the 3 mock clients extend it). Keep everything else.
3. Run brew install plantuml if plantuml is missing, then export all 3 .puml files in docs/ to PNG in docs/images/. In README.md under Docs, embed the 3 PNGs with ![](docs/images/...) above the links.
Append this prompt to docs/prompts.md as "Prompt 8 - Docs fixes". Run ./mvnw clean test, commit "step 8: update class diagram, add diagram images", then git push.
