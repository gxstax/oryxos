# Research: Controlled LLM Provider Access

## Decision 1: Lock the Boot 3.x-compatible Spring AI line

**Decision**: Import Spring AI `1.1.2` and Spring AI Alibaba
`1.1.2.4-security-fix`; use `spring-ai-alibaba-starter-dashscope` for the manually verified real
connector while retaining Spring Boot `3.5.7` as the project's dependency-management authority.

**Rationale**: The artifacts resolved successfully from Maven Central and their local bytecode is
available for API verification. The Alibaba artifact uses the Spring AI 1.1.2 API line and a Boot
3.5.x baseline. The security-fix build avoids selecting an older known-vulnerable patch.

**Alternatives considered**: Spring AI Alibaba 2.x was rejected because it targets the newer Spring
AI generation and would force an unrelated platform upgrade. Older 1.1.x Alibaba patches were
rejected in favor of the published security-fix build.

## Decision 2: Use generic Spring AI model contracts in ProviderService

**Decision**: Depend on `ChatModel`, `Prompt`, `ChatResponse`, and `ToolCallingChatOptions`, not on a
vendor model type inside `ProviderService`. Construct each DashScope model with
`RetryTemplate.builder().maxAttempts(1).build()` so one OryxOS request cannot trigger hidden
provider retries.

**Rationale**: Local `javap` inspection confirmed `ChatModel.call(Prompt): ChatResponse` and the
required options builder in Spring AI 1.1.2. A generic map keeps routing provider-neutral while the
configuration factory owns vendor construction.

**Alternatives considered**: `ChatClient` was rejected because its automatic orchestration boundary
is too broad. Type-based Spring bean discovery was rejected because same-type provider beans cannot
be mapped reliably to business names.

## Decision 3: Disable internal Tool execution in every request

**Decision**: Translate `OryxTool` metadata into schema-only Spring AI `ToolCallback` values before
calling ProviderService. The caller places them in the incoming Prompt options; ProviderService
preserves those callbacks and sets `internalToolExecutionEnabled(false)` on every call. The callback
has no Oryx Tool reference or execution path and fails closed if called unexpectedly.

**Rationale**: Spring AI 1.1.2 requires callbacks to transport Tool definitions, but its options
provide an explicit internal-execution switch. This retains protocol conversion without surrendering
execution to Spring AI.

**Alternatives considered**: Enabling automatic execution was rejected as a constitutional
violation. Passing no Tool definitions was rejected because it would lose model Tool intent.
Provider-specific raw Tool payloads were rejected because they duplicate protocol adaptation.

## Decision 4: Introduce the minimal OryxTool metadata contract now

**Decision**: Add `OryxTool` and an immutable `JsonSchema` value in `oryxos-core` with only the
metadata needed for schema translation. Tool execution, results, registry, policy, sandbox, and MCP
remain out of scope.

**Rationale**: The lesson's adapter harness needs the stable Oryx-side input contract. The user
explicitly approved delivering this minimal contract ahead of the later Tool implementation lesson.

**Alternatives considered**: Raw string arguments would avoid a contract but require later API
rewiring. Delaying schema adaptation would fail this feature's accepted requirements.

## Decision 5: Invert the audit dependency through core

**Decision**: Add `LlmCallAuditRecorder` and immutable `LlmCallAuditEntry` to `oryxos-core`.
`ProviderService` depends on the recorder; `oryxos-storage` supplies the JPA adapter.

**Rationale**: This preserves acyclic module dependencies and keeps storage implementation details
out of the provider module. The user explicitly approved this soft-gate decision.

**Alternatives considered**: Provider-to-storage dependency was rejected because it violates module
boundaries. Nesting the contract under ProviderService was rejected because it would make storage
depend on provider implementation API.

## Decision 6: Flyway owns both database schemas

**Decision**: Create same-version SQLite and PostgreSQL migrations for `llm_calls`, keep
`hibernate.ddl-auto=none`, and run repository tests against SQLite after production Flyway migration.

**Rationale**: This is the approved replacement for the course's obsolete hand-built test schema and
ensures both supported databases share field semantics.

**Alternatives considered**: Hibernate schema generation and edited historical migrations were
rejected by project governance. A SQLite-only migration was rejected because PostgreSQL is a
supported deployment mode.

## Decision 7: Audit failures are visible and errors are sanitized

**Decision**: Persist success/failure synchronously. Missing token usage remains null. Provider error
messages are bounded and scrubbed of authorization values, API-key/token patterns, and response-body
content. If failure auditing succeeds, rethrow the original provider exception; if audit persistence
fails, surface that persistence failure rather than silently returning or masking it.

**Rationale**: This satisfies exactly-once evidence for actual provider attempts and prevents secrets
or sensitive provider payloads from entering audit storage.

**Alternatives considered**: Logging-only audit and best-effort swallowed persistence errors were
rejected. Guessing absent token counts was rejected because it corrupts cost and usage evidence.

## Decision 8: Default verification remains hermetic

**Decision**: Unit and SQLite repository tests use mocks and local files only. Maven's default
Surefire discovery omits `*IT`; a property-activated test profile includes `**/*IT.java` when
`-Dgroups=...` is supplied. `PostgreSqlMigrationIT` runs against a CI PostgreSQL service under the
`database-integration` tag. `ProviderSmokeIT` lives in `oryxos-boot`, is tagged `integration`, and
requires an explicitly supplied DashScope API key when manually selected.

**Rationale**: CI must not depend on paid external calls, credentials, or provider availability.

**Alternatives considered**: Running real provider calls in default CI was rejected as flaky, costly,
and unsafe.
