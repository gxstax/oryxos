---

description: "Implementation tasks for controlled LLM Provider access"
---

# Tasks: Controlled LLM Provider Access

**Input**: Design documents from `specs/001-llm-provider/`

**Prerequisites**: [plan.md](plan.md), [spec.md](spec.md), [research.md](research.md),
[data-model.md](data-model.md), [contracts/](contracts/)

**Tests**: Harness-first is required. Write each listed test before or with its implementation and
observe the focused test fail for the intended missing behavior before making it pass.

**Organization**: Tasks are grouped by user story so routing, Tool intent transport, and durable audit
can be validated as separate increments after the shared contracts are ready.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel because it changes different files and has no incomplete dependency.
- **[Story]**: Maps the task to one of the feature specification's user stories.
- Every task contains exact file paths.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Lock the user-approved, locally verified dependencies and keep default verification
hermetic.

- [X] T001 Lock `spring-ai-bom:1.1.2` and `spring-ai-alibaba-bom:1.1.2.4-security-fix`, retain Spring Boot 3.5.7 dependency management for Flyway/PostgreSQL, keep default Surefire discovery excluding `*IT`, and add a property-activated profile that includes `**/*IT.java` whenever `-Dgroups=...` is supplied in `pom.xml`
- [X] T002 [P] Add Spring AI model and `spring-ai-alibaba-starter-dashscope` dependencies plus module test dependencies in `oryxos-provider/pom.xml`
- [X] T003 [P] Add Flyway core, SQLite/PostgreSQL database support, PostgreSQL runtime driver, and module test dependencies in `oryxos-storage/pom.xml`
- [X] T004 [P] Replace the temporary datasource auto-configuration exclusion with default SQLite datasource/Flyway vendor-location settings, keep `hibernate.ddl-auto=none`, add an empty-by-default `oryxos.providers` list, and document environment-variable list binding without a literal key in `oryxos-boot/src/main/resources/application.yaml`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Establish only the two user-approved cross-module contracts needed by all stories.

**⚠️ CRITICAL**: No user story implementation begins until these contracts compile and their
constructor validation is covered by the story harnesses.

- [X] T005 [P] Implement immutable schema metadata for canonical `Oryx Tool Schema Metadata.inputSchema` from `specs/001-llm-provider/data-model.md` in `oryxos-core/src/main/java/io/oryxos/core/tool/JsonSchema.java`
- [X] T006 [P] Implement the approved metadata-only `OryxTool` contract covering canonical `Oryx Tool Schema Metadata.name`, `Oryx Tool Schema Metadata.description`, and `Oryx Tool Schema Metadata.inputSchema` from `specs/001-llm-provider/data-model.md` in `oryxos-core/src/main/java/io/oryxos/core/tool/OryxTool.java`
- [X] T007 [P] Implement immutable `LlmCallAuditEntry` covering canonical `LLM Call Audit Entry.sessionId`, `.provider`, `.model`, `.promptTokens`, `.completionTokens`, `.totalTokens`, `.success`, `.errorMessage`, `.traceId`, `.durationMs`, and `.createdAt` from `specs/001-llm-provider/data-model.md` in `oryxos-core/src/main/java/io/oryxos/core/provider/LlmCallAuditEntry.java`
- [X] T008 [P] Implement the synchronous `LlmCallAuditRecorder` dependency-inversion contract from `specs/001-llm-provider/contracts/provider-api.md` in `oryxos-core/src/main/java/io/oryxos/core/provider/LlmCallAuditRecorder.java`

**Checkpoint**: Core Profile-independent contracts compile without provider-to-storage dependencies.

---

## Phase 3: User Story 1 - Select and Call the Intended Provider (Priority: P1) 🎯 MVP

**Goal**: Select exactly one explicitly named Provider from a Profile and perform one synchronous
model call without vendor details leaking upward.

**Independent Test**: Construct two distinguishable mock `ChatModel` values, select the second from a
Profile, and verify only it is called once; verify an unknown name calls neither model and names the
invalid provider in the failure.

### Tests for User Story 1

- [X] T009 [P] [US1] Write `ProfileTest` first for full field fidelity, immutable non-null collections (including immutable channel/schedule maps with their required keys), provider validation, duplicate registry rejection, and reflection-based absence of `skills`/`notifyChannels` in `oryxos-core/src/test/java/io/oryxos/core/profile/ProfileTest.java`
- [X] T010 [P] [US1] Write the routing and unknown-provider portions of `ProviderServiceTest`, including `按名路由_两个provider不串台` and pre-call rejection assertions, in `oryxos-provider/src/test/java/io/oryxos/provider/ProviderServiceTest.java`

### Implementation for User Story 1

- [X] T011 [US1] Implement immutable `Profile` and nested values using canonical `Profile.name`, `.description`, `.identity`, `.provider`, `.tools`, `.mcpServers`, `.channels`, `.schedules`, `.bootstrap`, `.settings`, `Identity.agentName`, `Identity.prompt`, `Provider Selection.name`, `.model`, and `.temperature` definitions from `specs/001-llm-provider/data-model.md` in `oryxos-core/src/main/java/io/oryxos/core/profile/Profile.java`
- [X] T012 [US1] Implement exact-name immutable lookup and duplicate rejection in `oryxos-core/src/main/java/io/oryxos/core/profile/ProfileRegistry.java`
- [X] T013 [P] [US1] Implement provider configuration binding for canonical `Provider Connection.name`, `.type`, `.apiKey`, and `.baseUrl` from `specs/001-llm-provider/data-model.md` in `oryxos-provider/src/main/java/io/oryxos/provider/config/ProviderProperties.java`
- [X] T014 [US1] Implement explicit configuration-driven DashScope `ChatModel` construction with duplicate, blank, unsupported-type, and missing-secret validation plus verified `RetryTemplate.builder().maxAttempts(1).build()` to disable hidden retries in `oryxos-provider/src/main/java/io/oryxos/provider/config/ProviderConfiguration.java`
- [X] T015 [P] [US1] Add the actionable unknown-provider exception in `oryxos-provider/src/main/java/io/oryxos/provider/ProviderNotFoundException.java`
- [X] T016 [US1] Implement immutable explicit-map lookup and one synchronous `ChatModel.call(Prompt)` path for `chat(String, Profile, Prompt)` in `oryxos-provider/src/main/java/io/oryxos/provider/ProviderService.java`
- [X] T017 [US1] Run the focused Profile and routing harness with JDK 21 and make `ProfileTest` plus the US1 portion of `ProviderServiceTest` pass without external network access using `mvn -pl oryxos-core,oryxos-provider -am test`

**Checkpoint**: Profile construction/lookup and explicit multi-Provider routing work independently.

---

## Phase 4: User Story 2 - Return Tool Intent Without Executing It (Priority: P2)

**Goal**: Preserve complete Tool schema and model Tool-call intent while guaranteeing zero Tool
execution in the Provider layer.

**Independent Test**: Pass a nested/array/required-field schema through the adapter, capture the
outbound Prompt, verify exact definition fidelity and `internalToolExecutionEnabled=false`, and
verify the Oryx Tool implementation is never invoked.

### Tests for User Story 2

- [X] T018 [P] [US2] Write `ToolSchemaAdapterTest` first for canonical `Oryx Tool Schema Metadata.name`, `.description`, and `.inputSchema` fidelity, including nested objects, arrays, required fields, and empty properties, in `oryxos-provider/src/test/java/io/oryxos/provider/ToolSchemaAdapterTest.java`
- [X] T019 [US2] Extend `ProviderServiceTest` first with `带工具schema调用_请求里关闭了自动执行`: use `ToolSchemaAdapter` to place schema-only callbacks in the incoming Prompt, capture copied `ToolCallingChatOptions`, assert callback preservation, returned Tool intent preservation, and zero Tool invocation in `oryxos-provider/src/test/java/io/oryxos/provider/ProviderServiceTest.java`

### Implementation for User Story 2

- [X] T020 [US2] Implement schema-only Spring AI `ToolCallback` translation that retains no executable Oryx Tool reference and fails closed if unexpectedly called in `oryxos-provider/src/main/java/io/oryxos/provider/ToolSchemaAdapter.java`
- [X] T021 [US2] Copy the incoming Prompt while preserving its schema-only Tool callbacks, applying profile model/temperature, and unconditionally setting `internalToolExecutionEnabled(false)`; return `ChatResponse` Tool intents unchanged in `oryxos-provider/src/main/java/io/oryxos/provider/ProviderService.java`
- [X] T022 [US2] Run `ToolSchemaAdapterTest` and the US2 `ProviderServiceTest` cases with JDK 21 and verify no real credentials, external calls, or Tool execution using `mvn -pl oryxos-provider -am test`

**Checkpoint**: Tool metadata crosses the Provider boundary, but execution remains entirely outside it.

---

## Phase 5: User Story 3 - Audit Every Model Call Outcome (Priority: P3)

**Goal**: Persist one durable, sanitized audit row for every successful or failed actual Provider call
and preserve failure propagation semantics.

**Independent Test**: Execute one mock success and one mock provider failure, then verify exactly one
correlated row per attempt with correct outcome/token semantics; migrate a clean SQLite database
through production Flyway locations and inspect the `success` and `error_message` columns.

### Tests for User Story 3

- [X] T023 [P] [US3] Write `LlmCallRepositoryTest` first to run production SQLite Flyway migrations, keep Hibernate DDL disabled, persist/read canonical `LlmCall Persistence Entity` fields, and inspect real `success`/`error_message` columns in `oryxos-storage/src/test/java/io/oryxos/storage/llm/LlmCallRepositoryTest.java`; also write tagged `PostgreSqlMigrationIT` to run the PostgreSQL migration and verify equivalent columns against an environment-supplied CI database in `oryxos-storage/src/test/java/io/oryxos/storage/llm/PostgreSqlMigrationIT.java`
- [X] T024 [P] [US3] Extend `ProviderServiceTest` first with success audit, `调用失败_审计必须留下success为false的记录`, exactly-once recording, missing-usage nulls, original-exception propagation, audit-write failure, MDC trace correlation, and secret/response-body sanitization cases in `oryxos-provider/src/test/java/io/oryxos/provider/ProviderServiceTest.java`

### Implementation for User Story 3

- [X] T025 [P] [US3] Create the SQLite `llm_calls` migration with canonical `LlmCall Persistence Entity.id`, `.sessionId`, `.provider`, `.model`, `.promptTokens`, `.completionTokens`, `.totalTokens`, `.success`, `.errorMessage`, `.traceId`, `.durationMs`, and `.createdAt` mappings from `specs/001-llm-provider/data-model.md` in `oryxos-storage/src/main/resources/db/migration/sqlite/V1__create_llm_calls.sql`
- [X] T026 [P] [US3] Create the equivalent same-version PostgreSQL `llm_calls` migration and indexes for the same canonical fields in `oryxos-storage/src/main/resources/db/migration/postgresql/V1__create_llm_calls.sql`
- [X] T027 [US3] Implement JPA `LlmCall` mappings for every canonical `LlmCall Persistence Entity` field from `specs/001-llm-provider/data-model.md` in `oryxos-storage/src/main/java/io/oryxos/storage/llm/LlmCall.java`
- [X] T028 [P] [US3] Implement Spring Data access in `oryxos-storage/src/main/java/io/oryxos/storage/llm/LlmCallRepository.java`
- [X] T029 [US3] Implement the synchronous core-contract-to-JPA adapter in `oryxos-storage/src/main/java/io/oryxos/storage/llm/LlmCallAuditRecorderAdapter.java`
- [X] T030 [US3] Implement duration/usage extraction, MDC `traceId`, bounded error sanitization, one success/failure record, audit-before-rethrow, and visible audit-write failure semantics in `oryxos-provider/src/main/java/io/oryxos/provider/ProviderService.java`
- [X] T031 [US3] Run the focused provider/storage harness with JDK 21 and make all US3 unit/repository cases pass offline using `mvn -pl oryxos-provider,oryxos-storage -am test`

**Checkpoint**: Success and failure attempts remain durably auditable across restart on the local database.

---

## Phase 6: Integration Smoke and Cross-Cutting Verification

**Purpose**: Add the operator-triggered real connector proof and enforce all lesson-level invariants.

- [X] T032 Add boot-module test dependencies in `oryxos-boot/pom.xml`, then add credential-gated `@Tag("integration")` Qwen/DashScope call with non-empty response and a durable correlated `success=true` row in `oryxos-boot/src/test/java/io/oryxos/boot/provider/ProviderSmokeIT.java`
- [X] T033 Prove default Surefire omits all `*IT` classes, prove `-Dgroups=integration` discovers only `ProviderSmokeIT`, configure a PostgreSQL service and `-Dgroups=database-integration` migration gate in `.github/workflows/ci.yml`, and document both exact invocations in `specs/001-llm-provider/quickstart.md`
- [X] T034 Run JDK 21 `mvn --batch-mode clean verify` and fix implementation defects without disabling tests, weakening assertions, or bypassing Spotless/Checkstyle/SpotBugs/Find Security Bugs
- [X] T035 Verify delivery existence and global invariants with repository searches: no `ProfileLoader`/`.oryxos/profiles/`, no `ChatClient` automatic Tool path, no Reactor/WebFlux/`CompletableFuture` application code, no literal Provider key, explicit `Map<String, ChatModel>`, matching migration versions/columns, and no fallback/retry/hedge/circuit-breaker implementation
- [X] T036 Record the optional real `ProviderSmokeIT` as passed only if an operator supplies a real key and runs it; otherwise list it explicitly as not executed in the lesson completion report at `specs/001-llm-provider/verification.md`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies.
- **Foundational (Phase 2)**: Depends on dependency setup and blocks every user story.
- **US1 (Phase 3)**: Depends on Foundational and is the MVP.
- **US2 (Phase 4)**: Depends on US1's `ProviderService` call boundary and foundational `OryxTool`.
- **US3 (Phase 5)**: Depends on US1's call boundary and foundational audit contract; repository work can
  proceed in parallel with US2 after Phase 2.
- **Integration/Verification (Phase 6)**: Depends on all selected user stories.

### User Story Dependencies

- **US1 (P1)**: No story dependency after Phase 2.
- **US2 (P2)**: Uses the US1 Provider call boundary but remains independently testable with mocks.
- **US3 (P3)**: Uses the US1 call boundary; storage tests are independently executable.

### Within Each User Story

- Write and run the named failing harness case before its implementation.
- Implement immutable values before registries/services that consume them.
- Implement Flyway migration before making repository persistence pass.
- Make focused module tests green before the next story or full build.

### Parallel Opportunities

- T002, T003, and T004 can run in parallel after T001's version decisions are known.
- T005 through T008 touch distinct core files and can run in parallel.
- T009 and T010 can be authored in parallel.
- T013 and T015 can run in parallel with T011/T012 once signatures are fixed.
- T018 can be authored while T019 extends a different test concern, but T019 shares
  `ProviderServiceTest.java` with later T024 and must be completed first.
- T023 and T024 can be authored in parallel; T025 and T026 can be implemented in parallel.
- US2 work and US3 storage-only work can proceed in parallel after US1.

---

## Parallel Example: User Story 3

```text
Task T023: Write the Flyway/JPA repository harness in LlmCallRepositoryTest.java.
Task T024: Write success/failure/sanitization audit cases in ProviderServiceTest.java.

After the tests exist:
Task T025: Create the SQLite V1 migration.
Task T026: Create the PostgreSQL V1 migration.
```

---

## Implementation Strategy

### MVP First (User Story 1)

1. Complete dependency and shared-contract phases.
2. Write `ProfileTest` and routing cases first.
3. Implement Profile, registry, configuration, and explicit routing.
4. Stop and run the focused offline US1 harness.

### Incremental Delivery

1. **US1**: explicit, synchronous Provider routing.
2. **US2**: schema transport with internal execution disabled.
3. **US3**: durable success/failure audit through both database migration tracks.
4. **Final**: tagged real smoke scaffold and full project gates.

### Guardrails

- Do not add `ProfileLoader`, `.oryxos/profiles/`, ReAct, Tool execution/registry/MCP, REST APIs,
  fallback, retry, hedge, or circuit breaking.
- Do not add any public type, configuration key, table, Profile field, or endpoint not approved by
  [plan.md](plan.md); stop at the soft gate if implementation requires one.
- Never use a real key in source, configuration, test fixtures, logs, or audit rows.
- Do not commit, push, or run packaging scripts as part of this task list.
