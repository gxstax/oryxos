# Implementation Plan: Controlled LLM Provider Access

**Branch**: `016-lesson16-provider` | **Date**: 2026-12-27 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/001-llm-provider/spec.md`

## Summary

Implement one synchronous, explicitly routed LLM call boundary. `Profile` and shared provider/audit
contracts live in `oryxos-core`; Spring AI Alibaba integration, tool-schema translation, provider
configuration, and `ProviderService` live in `oryxos-provider`; JPA persistence and matching
SQLite/PostgreSQL Flyway migrations live in `oryxos-storage`. Every attempted provider call is
recorded once on success or failure, while Spring AI internal tool execution is always disabled.

## Technical Context

**Language/Version**: Java 21

**Primary Dependencies**: Spring Boot 3.5.7; Spring AI 1.1.2;
Spring AI Alibaba `1.1.2.4-security-fix` (`spring-ai-alibaba-starter-dashscope`); Spring Data JPA;
Flyway; SQLite JDBC; PostgreSQL JDBC; JUnit 5; Mockito

**Storage**: SQLite by default and PostgreSQL 14+ as a deployment option; JPA repositories over a
Flyway-managed `llm_calls` table; `hibernate.ddl-auto=none`

**Testing**: JUnit 5 and Mockito unit tests; repository integration tests using production SQLite
and PostgreSQL Flyway migrations (PostgreSQL service in CI); manually selected `@Tag("integration")`
DashScope/Qwen smoke test assembled in `oryxos-boot`

**Target Platform**: Server-side JVM on Linux/macOS development environments and enterprise Linux
or Kubernetes deployments

**Project Type**: Maven multi-module Spring Boot application

**Performance Goals**: Provider routing and request adaptation add constant-time local work around
one external synchronous call; audit duration measures the provider call boundary in milliseconds

**Constraints**: Explicit `provider name -> ChatModel` map; no type-scanning inference, hidden retry,
fallback, hedging, reactive application flow, or automatic Tool execution; credentials come only
from environment variables or approved Secrets; default tests are offline and credential-free

**Scale/Scope**: Multiple registered Profiles and Provider connections per process; one model call
per `chat` invocation; one durable audit row per attempted provider call

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Design evidence | Status |
|---|---|---|
| Self-owned ReAct loop | Provider performs one call only and returns tool intent; no loop is introduced | PASS |
| Narrow Spring AI boundary | Spring AI is used only for protocol conversion and Tool schema transport; internal Tool execution is forced off | PASS |
| Explicit Provider routing | `ProviderService` receives an immutable name-to-`ChatModel` map and rejects unknown names before `call` | PASS |
| One directory defines one Agent | This feature delivers only the Profile model; no `.oryxos/profiles/` or `ProfileLoader` is created | PASS |
| Audit from day one | Success and failure paths synchronously call `LlmCallAuditRecorder`; storage persists both outcomes | PASS |
| Real-path Sandbox | No filesystem, shell, HTTP Tool, or SMTP action is added; model egress is limited to the configured provider | PASS |
| Synchronous core | Only `ChatModel.call(Prompt)` is used; no Reactor, WebFlux application flow, `CompletableFuture`, or custom pool | PASS |
| Unified Tool infrastructure | User-approved early `OryxTool` metadata contract lives in core; no registry or execution implementation is added | PASS |
| Persistence governance | Same migration version and equivalent columns are created under SQLite and PostgreSQL vendor paths | PASS |
| Quality gates | Harness tests precede or accompany implementation; JDK 21 `mvn clean verify` remains the release gate | PASS |

### Post-Design Re-check

The design preserves acyclic dependencies: `oryxos-provider -> oryxos-core` and
`oryxos-storage -> oryxos-core`; provider never imports a storage implementation. The user approved
two required cross-module public concepts on 2026-12-27: the core LLM audit contract and early
minimal `OryxTool` schema metadata contract. No further public endpoint, configuration namespace,
Profile field, or table is introduced.

## Project Structure

### Documentation (this feature)

```text
specs/001-llm-provider/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── provider-api.md
│   └── persistence.md
└── tasks.md
```

### Source Code (repository root)

```text
pom.xml
oryxos-core/
├── pom.xml
└── src/
    ├── main/java/io/oryxos/core/
    │   ├── profile/
    │   │   ├── Profile.java
    │   │   └── ProfileRegistry.java
    │   ├── provider/
    │   │   ├── LlmCallAuditEntry.java
    │   │   └── LlmCallAuditRecorder.java
    │   └── tool/
    │       ├── JsonSchema.java
    │       └── OryxTool.java
    └── test/java/io/oryxos/core/profile/ProfileTest.java

oryxos-provider/
├── pom.xml
└── src/
    ├── main/java/io/oryxos/provider/
    │   ├── ProviderService.java
    │   ├── ProviderNotFoundException.java
    │   ├── ToolSchemaAdapter.java
    │   └── config/
    │       ├── ProviderConfiguration.java
    │       └── ProviderProperties.java
    └── test/java/io/oryxos/provider/
        ├── ProviderServiceTest.java
        └── ToolSchemaAdapterTest.java

oryxos-storage/
├── pom.xml
└── src/
    ├── main/java/io/oryxos/storage/llm/
    │   ├── LlmCall.java
    │   ├── LlmCallAuditRecorderAdapter.java
    │   └── LlmCallRepository.java
    ├── main/resources/db/migration/
    │   ├── sqlite/V1__create_llm_calls.sql
    │   └── postgresql/V1__create_llm_calls.sql
    └── test/java/io/oryxos/storage/llm/
        ├── LlmCallRepositoryTest.java
        └── PostgreSqlMigrationIT.java

oryxos-boot/
├── pom.xml
├── src/main/resources/
│   ├── application.yaml
│   └── application-prod.yaml
└── src/test/java/io/oryxos/boot/provider/ProviderSmokeIT.java
```

**Structure Decision**: Keep all cross-module contracts and immutable values in `oryxos-core`.
Provider owns Spring AI adaptation and construction; storage owns JPA/Flyway implementation. Boot
configuration exposes `oryxos.providers` entries without adding a REST or CLI surface.

## Implementation Strategy

1. Lock Spring AI/Spring AI Alibaba BOMs in the parent and add module-scoped dependencies. Add
   Flyway core/vendor modules and PostgreSQL runtime support through Spring Boot dependency
   management. Keep Surefire defaults (which do not discover `*IT`) for normal builds and add a
   property-activated profile that includes `**/*IT.java` when `-Dgroups=...` is supplied.
2. Add immutable Profile values with constructor validation and defensive immutable collections.
   Keep `skills` and `notify_channels` absent. Add duplicate-safe `ProfileRegistry` lookup.
3. Add the user-approved early Tool metadata contract (`OryxTool` plus `JsonSchema`) only; do not add
   Tool execution, registry, policy, sandbox, or MCP behavior.
4. Add the user-approved `LlmCallAuditRecorder` and immutable `LlmCallAuditEntry` in core. Provider
   records through the contract; storage maps the entry to JPA.
5. Add Provider configuration that explicitly constructs named `ChatModel` entries. Duplicate,
   blank, missing-secret, and unsupported provider configuration fails before service use. The
   initial real connector is DashScope/Qwen; every constructed model receives a verified
   `RetryTemplate.builder().maxAttempts(1).build()` so the provider layer cannot hide retries.
6. Adapt Oryx Tool metadata independently to a schema-only Spring AI `ToolCallback`. Its callback
   body must never call an Oryx Tool and must fail closed if Spring AI invokes it unexpectedly.
7. Implement `ProviderService.chat(String sessionId, Profile profile, Prompt prompt)` as a single
   explicit lookup and synchronous `ChatModel.call`. Preserve schema-only callbacks already present
   in the incoming Prompt options while applying model/temperature and forcing
   `internalToolExecutionEnabled(false)`. Read optional correlation from MDC `traceId`; do not depend
   on `oryxos-web`.
8. Sanitize failure text before persistence by removing authorization values, common API-key/token
   patterns, and provider response bodies; preserve only a bounded diagnostic message. Re-throw the
   original provider exception after a successful failure audit. Surface audit-write failures.
9. Add matching Flyway migrations and test SQLite through Flyway with Hibernate schema generation
   disabled. Add `PostgreSqlMigrationIT` that runs the PostgreSQL migration against a CI PostgreSQL
   service, selected with `-Dgroups=database-integration`; default local tests remain service-free.
10. Implement harness-first tests, then run module tests and the full JDK 21 Maven verification.
    Assemble the real provider + durable storage smoke test in `oryxos-boot`; keep it manual and
    credential-gated.

## Dependency/API Verification Evidence

- Maven Central resolution succeeded locally for Spring AI Alibaba
  `spring-ai-alibaba-starter-dashscope:1.1.2.4-security-fix`, Flyway, and PostgreSQL JDBC.
- Local `spring-ai-model:1.1.2` bytecode confirms:
  - `ChatModel.call(Prompt): ChatResponse`
  - `Prompt(List<Message>, ChatOptions)`
  - `ToolCallingChatOptions.Builder.internalToolExecutionEnabled(Boolean)`
  - `ToolCallback.getToolDefinition()` and `ToolDefinition.name/description/inputSchema`
  - `ChatResponse.getMetadata().getUsage()` token access
- Local DashScope bytecode confirms `DashScopeChatModel.Builder`, `DashScopeApi.Builder`, and
  `DashScopeChatOptions` tool callbacks plus `internalToolExecutionEnabled(Boolean)`.
- Local Spring Retry 2.0.12 bytecode confirms
  `RetryTemplate.builder().maxAttempts(1).build()` for disabling hidden retries.

## Complexity Tracking

No Constitution violation requires justification. The two early public contracts were explicit soft
gates and were approved by the user before design: dependency-inverted audit recording and the
minimal `OryxTool` metadata contract needed by this lesson's schema harness.
