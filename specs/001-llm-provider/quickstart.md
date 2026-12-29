# Quickstart Validation: Controlled LLM Provider Access

## Prerequisites

- JDK 21 selected through `JAVA_HOME`.
- Maven 3.9+.
- No real Provider key is needed for default verification.
- For the optional real smoke test only, provide the documented DashScope key through an environment
  variable; never place it in a file or command history.

## 1. Verify resolved dependencies

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) \
  mvn --batch-mode -pl oryxos-provider -am dependency:tree
```

Expected: Spring AI 1.1.2 and Spring AI Alibaba `1.1.2.4-security-fix` resolve with no version error.

## 2. Run the offline harness

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) mvn --batch-mode test
```

Expected:

- `ProfileTest` proves field fidelity, immutable non-null collections, and absence of
  `skills`/`notifyChannels`.
- `ProviderServiceTest` proves exact routing, unknown-provider rejection, success/failure audit,
  exception propagation, and disabled internal Tool execution.
- `ToolSchemaAdapterTest` proves nested JSON schema fidelity and zero Tool execution.
- `LlmCallRepositoryTest` proves the production SQLite Flyway migration creates a readable/writable
  table with `success` and `error_message`.
- `ProviderSmokeIT` and `PostgreSqlMigrationIT` are not discovered by the default command.

## 3. Run all project gates

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) mvn --batch-mode clean verify
```

Expected: existing lesson-15 tests and the new provider/storage tests all pass, including Spotless,
Checkstyle, SpotBugs, and Find Security Bugs.

## 4. Validate the PostgreSQL migration gate

CI starts a PostgreSQL service and runs:

```bash
ORYXOS_POSTGRES_TEST_URL='jdbc:postgresql://localhost:5432/oryxos_test' \
ORYXOS_POSTGRES_TEST_USERNAME='oryxos' \
ORYXOS_POSTGRES_TEST_PASSWORD='oryxos' \
JAVA_HOME=$(/usr/libexec/java_home -v 21) \
  mvn --batch-mode -pl oryxos-storage -am -Dgroups=database-integration test
```

Expected: `PostgreSqlMigrationIT` applies the PostgreSQL vendor migration and verifies the same
required columns and success/failure semantics as SQLite. This uses disposable CI credentials, never
production credentials. Also confirm no source code uses `ChatClient` automatic Tool execution,
Reactor application flows, `CompletableFuture`, type-scanned Provider inference, or hidden retries.

## 5. Optional real Provider smoke test

Run only when an operator explicitly supplies a real key:

```bash
DASHSCOPE_API_KEY='<set-outside-source-control>' \
JAVA_HOME=$(/usr/libexec/java_home -v 21) \
  mvn --batch-mode -pl oryxos-boot -am -Dgroups=integration test
```

Expected: one non-empty Qwen response and one correlated `success=true` audit record. If this manual
scenario is not run, report it as not executed rather than passed.
