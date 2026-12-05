# LLM Gateway — Context, Requirements, Use Cases

## Context
Apps that use AI call many model providers, each with different prices, speeds and failure modes.
The LLM Gateway is one REST API in front of all models. It authenticates callers, limits their
request rate and budget, caches repeated prompts, routes each prompt to the best model for the
caller's goal (cheapest, fastest or best quality), falls back when a model is down, and tracks
token usage and cost. It runs as one Spring Boot application (monolith).

## Requirements
Functional
- FR-1 Accept a prompt with a routing mode: CHEAPEST, FASTEST or BEST.
- FR-2 Reject requests without a valid API key.
- FR-3 Limit each key to N requests per minute.
- FR-4 Stop a key that has spent its budget.
- FR-5 Return cached answers for repeated prompts (same prompt + same mode).
- FR-6 Route to the model that best matches the mode.
- FR-7 Fall back to the next model if the chosen one is down.
- FR-8 Track requests, tokens and cost per key and per model.
- FR-9 Let an admin mark a model up or down (for testing and demos).

Non-functional
- NFR-1 Runs as one deployable Spring Boot app, data kept in memory.
- NFR-2 Every acceptance criterion has an automated test.
- NFR-3 Adding a new model provider needs one new class, no changes to routing code.

## Use cases
| ID   | Use case                   | Primary actor              |
|------|----------------------------|----------------------------|
| UC-1 | Send a prompt              | Client app                 |
| UC-2 | Check the request          | System (included by UC-1)  |
| UC-3 | Route to a model           | System (included by UC-1)  |
| UC-4 | Fall back to another model | System (extends UC-3)      |
| UC-5 | View usage and cost        | Client app                 |
| UC-6 | Set model status           | Admin                      |

## UC-1 Send a prompt
Actor: Client app. Precondition: the caller has an API key from the seed list.
Main flow:
1. Client sends a prompt and a routing mode with its API key.
2. System checks the request (UC-2): key, rate limit, budget, cache.
3. System routes to a model (UC-3).
4. Model returns an answer.
5. System records tokens and cost.
6. System returns the answer, the model used, tokens and cost.
   Alternate flows:
   1a. Empty prompt: 400 INVALID_REQUEST.
   2a. Invalid key: 401 INVALID_API_KEY.
   2b. Too many requests this minute: 429 RATE_LIMITED.
   2c. Budget used up: 402 BUDGET_EXCEEDED.
   2d. Same prompt + mode already answered: return the cached answer, cost 0, no model call.
   3a. Chosen model is down: fall back to the next model (UC-4).
   3b. All models are down: 503 ALL_MODELS_UNAVAILABLE.

## Seed data
API keys
| Key       | Owner | Requests per minute | Budget |
|-----------|-------|---------------------|--------|
| key-alice | Alice | 5                   | $1.00  |
| key-bob   | Bob   | 20                  | $5.00  |

Models (mock)
| Model       | Cost per 1K tokens | Latency | Quality (1-5) |
|-------------|--------------------|---------|---------------|
| claude-mock | $0.003             | 200 ms  | 5             |
| gpt-mock    | $0.010             | 400 ms  | 4             |
| local-mock  | $0.000             | 900 ms  | 2             |

Routing: CHEAPEST = lowest cost, FASTEST = lowest latency, BEST = highest quality.
Fallback order = the same ranking, skipping models that are down.
Tokens = prompt characters / 4 (rounded up) + answer characters / 4 (rounded up).

## Acceptance criteria
| ID   | Given                                     | When                              | Then                                                  |
|------|-------------------------------------------|-----------------------------------|-------------------------------------------------------|
| AC-1 | key-alice is valid, all models up         | Alice sends "Hello" with CHEAPEST | 200, model = local-mock, cost = 0                     |
| AC-2 | no key or an unknown key                  | a prompt is sent                  | 401 INVALID_API_KEY                                   |
| AC-3 | Alice already sent 5 requests this minute | Alice sends a 6th                 | 429 RATE_LIMITED                                      |
| AC-4 | Alice got an answer for "Hello"/CHEAPEST  | Alice sends the same again        | 200, cached = true, cost = 0, no model called         |
| AC-5 | claude-mock is down                       | Bob sends a prompt with FASTEST   | 200, model = gpt-mock, fallbackUsed = true            |
| AC-6 | all models are down                       | Bob sends a prompt                | 503 ALL_MODELS_UNAVAILABLE                            |
| AC-7 | Alice has spent her $1.00 budget          | Alice sends a prompt              | 402 BUDGET_EXCEEDED                                   |
| AC-8 | Bob made 3 successful requests            | Bob asks for usage                | 3 requests, total tokens, total cost, split per model |
| AC-9 | key-bob is valid                          | Bob sends an empty prompt         | 400 INVALID_REQUEST                                   |

## Endpoints
- POST /api/v1/chat                       header X-API-Key, body { "prompt": "Hello", "mode": "CHEAPEST" }
- GET  /api/v1/usage                      header X-API-Key
- GET  /api/v1/models
- POST /api/v1/admin/models/{name}/status body { "up": false }