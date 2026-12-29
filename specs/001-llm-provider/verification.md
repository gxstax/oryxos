# Lesson 16 Verification Report

**Date**: 2026-12-28

## Automated Gates

| Gate | Result | Evidence |
|---|---|---|
| JDK 21 Maven reactor | PASS | `JAVA_HOME=$(/usr/libexec/java_home -v 21) mvn --batch-mode clean verify` |
| Unit/repository tests | PASS | 21 tests total: 4 core, 8 provider, 1 storage, 6 web, 2 CLI; 0 failures/errors/skips |
| Spotless | PASS | All Java sources clean |
| Checkstyle | PASS | 0 violations in every module |
| SpotBugs + Find Security Bugs | PASS | 0 findings in modules containing bytecode |
| SQLite Flyway migration | PASS | Production `db/migration/sqlite/V1__create_llm_calls.sql` applied by `LlmCallRepositoryTest` |
| Runtime smoke | PASS | Fat JAR started without a Provider key; Flyway/JPA initialized and HTTP foundation smoke passed on port 18080 |
| VS Code diagnostics | PASS | No warnings or errors |

The final successful reactor output is stored by the session harness in
`tool-results/bz6y9t48o.txt`.

## Lesson Harness Mapping

| Required class | Evidence |
|---|---|
| `ProfileTest` | 4 passing cases: field fidelity, immutable collections, validation, no Skill/notification fields, exact registry lookup |
| `ProviderServiceTest` | 7 passing cases: explicit routing, unknown Provider, Tool execution disabled, Tool intent preservation, success/failure audit, missing usage, audit failure |
| `ToolSchemaAdapterTest` | 1 passing case: nested schema fidelity and fail-closed callback with no Tool execution reference |
| `LlmCallRepositoryTest` | 1 passing case: production Flyway migration, JPA persistence, real `success`/`error_message` columns |
| `ProviderSmokeIT` | Present, non-empty, tagged `integration`, compiled, and omitted from default CI; real call not executed without an operator key |

`PostgreSqlMigrationIT` is also present and tagged `database-integration`. The CI workflow starts a
disposable PostgreSQL 16 service and invokes it through `-Dgroups=database-integration`.

## Delivery Inventory

- Core: `Profile`, `ProfileRegistry`, minimal approved `OryxTool`/`JsonSchema`,
  `LlmCallAuditEntry`, `LlmCallAuditRecorder`.
- Provider: explicit `Map<String, ChatModel>`, single-attempt DashScope construction,
  `ProviderService`, `ToolSchemaAdapter`, Provider configuration, actionable unknown-provider error.
- Storage: `LlmCall`, `LlmCallRepository`, `LlmCallAuditRecorderAdapter`, SQLite/PostgreSQL V1
  migrations.
- Boot: zero-key startup, explicit Spring AI Alibaba auto-configuration disablement, repository/entity
  discovery, workspace-backed default SQLite path.
- CI: default offline suite plus PostgreSQL migration gate; real LLM call remains manual.

## Global Invariants

1. **Sandbox boundary**: No File/Shell/HTTP/SMTP Tool execution is delivered in this lesson. The only
   external call is the administrator-configured LLM connection; Tool egress remains deferred to the
   Tool/Sandbox lessons.
2. **Audit**: Every actual `ChatModel.call` success or failure synchronously creates exactly one
   `llm_calls` event; failure is audited before propagation and audit-write failure remains visible.
3. **Secrets**: No literal Provider credential was found in source/config/CI. Credentials bind from
   environment variables, and audit errors redact authorization/key/token/response-body values.
4. **Session identity**: Provider accepts an existing `sessionId`; it does not construct or combine
   session identities.
5. **Synchronous core**: No Reactor/WebFlux application code, `CompletableFuture`, or custom thread
   pool was added.
6. **Tool execution ownership**: `internalToolExecutionEnabled(false)` is forced on every call;
   schema callbacks are fail-closed and retain no executable `OryxTool` reference.

## Not Executed Locally

- `ProviderSmokeIT`: requires a real `DASHSCOPE_API_KEY` and incurs an external model call. It was not
  run and is not reported as passed.
- `PostgreSqlMigrationIT`: requires a PostgreSQL service. It was not run locally; the executable CI
  service gate is configured but no remote CI run was observed in this session.

## Manual Commands

```bash
# Real Provider smoke
DASHSCOPE_API_KEY='<operator-supplied>' \
JAVA_HOME=$(/usr/libexec/java_home -v 21) \
  mvn --batch-mode -pl oryxos-boot -am -Dgroups=integration test

# Local PostgreSQL migration verification (when a disposable database is available)
ORYXOS_POSTGRES_TEST_URL='jdbc:postgresql://localhost:5432/oryxos_test' \
ORYXOS_POSTGRES_TEST_USERNAME='oryxos' \
ORYXOS_POSTGRES_TEST_PASSWORD='<local-test-password>' \
JAVA_HOME=$(/usr/libexec/java_home -v 21) \
  mvn --batch-mode -pl oryxos-storage -am -Dgroups=database-integration test
```
