# LLM Audit Persistence Contract

## Table

Table name: `llm_calls`.

Required columns:

- `id`
- `session_id`
- `provider`
- `model`
- `prompt_tokens`
- `completion_tokens`
- `total_tokens`
- `success`
- `error_message`
- `trace_id`
- `duration_ms`
- `created_at`

Success rows set `success=true` and `error_message=null`. Failure rows set `success=false` and store
only a bounded, sanitized reason. Token counts are nullable and are never guessed.

## Migration contract

- SQLite and PostgreSQL scripts use the same Flyway version.
- Migrations are append-only after release.
- Hibernate schema creation and update remain disabled.
- Repository tests migrate a clean SQLite database with production Flyway locations before using
  JPA.
- `PostgreSqlMigrationIT` applies the PostgreSQL vendor migration against a disposable CI PostgreSQL
  service and verifies equivalent required columns; default local unit tests remain service-free.

## Failure semantics

- One actual model call creates exactly one audit attempt.
- A provider failure is audited before the original provider exception is rethrown.
- An audit write failure is propagated and never reduced to a warning.
- Unknown provider rejection occurs before model invocation and therefore does not create a model
  attempt row.
