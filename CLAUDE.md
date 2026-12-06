# LLM Gateway — rules for Claude Code
- Read docs/ first and follow it exactly: 01-context-and-use-cases.md, class-diagram.puml,
  sequence-diagram.puml, openapi.yaml, prompts.md.
- Java 25, Spring Boot 4, Maven. Base package: com.mazen.gateway.
- Layers: web -> application -> domain <- infrastructure.
  Domain is plain Java (no Spring annotations). Infrastructure implements the domain ports.
- Simple, classroom-style code. No code comments.
- After every task run ./mvnw -q compile (and ./mvnw test once tests exist) and fix all errors.
- Do not edit files in docs/ unless asked.