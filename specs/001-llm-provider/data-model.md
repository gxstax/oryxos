# Data Model: Controlled LLM Provider Access

## Profile

Immutable runtime configuration derived later from one Agent directory.

| Field | Shape | Validation |
|---|---|---|
| `name` | string | Required, non-blank, unique in `ProfileRegistry` |
| `description` | string | Non-null; blank allowed |
| `identity` | nested value | Required; contains `agentName` and `prompt` |
| `provider` | nested value | Required; contains provider `name`, `model`, and `temperature` |
| `tools` | ordered string list | Non-null immutable collection; names only |
| `mcpServers` | ordered string list | Non-null immutable collection |
| `channels` | ordered list of string maps | Non-null immutable collection; each immutable map has a non-blank `name` |
| `schedules` | ordered list of string maps | Non-null immutable collection; each immutable map has non-blank `cron`, `zone`, and `message` |
| `bootstrap` | ordered string list | Non-null immutable collection |
| `settings` | nested value | Required; positive `maxIterations` and `maxHistoryTurns` |

`provider.name` and `provider.model` are non-blank. `provider.temperature` must be in the range accepted
by the selected model boundary (0.0 through 2.0 for this feature). Profile deliberately has no
`skills` or `notifyChannels` field.

### Identity

| Field | Shape | Validation |
|---|---|---|
| `agentName` | string | Required, non-blank |
| `prompt` | string | Required, non-blank |

### Provider Selection

| Field | Shape | Validation |
|---|---|---|
| `name` | string | Required, non-blank; must match an explicitly configured Provider |
| `model` | string | Required, non-blank |
| `temperature` | decimal | Required, 0.0 to 2.0 inclusive |

## Profile Registry

An in-memory immutable-name index.

- Key: exact Profile `name`.
- Duplicate registration during construction is rejected.
- Lookup is exact and never falls back to another Profile.
- Filesystem loading and runtime mutation are out of scope.

## Provider Connection

A globally named connection definition used to construct one `ChatModel`.

| Field | Shape | Validation |
|---|---|---|
| `name` | string | Required, non-blank, unique |
| `type` | enum/string | Initially `dashscope`; unsupported values fail startup |
| `apiKey` | secret placeholder | Must resolve from environment/Secret; never persisted or logged |
| `baseUrl` | optional URI | Valid HTTPS endpoint when supplied |

The service holds an immutable `Map<String, ChatModel>`. No provider identity is inferred from Java
type, bean order, or classpath scanning.

## Oryx Tool Schema Metadata

`OryxTool` supplies only name, description, and immutable JSON schema metadata in this feature.
Execution behavior is not part of the model.

| Field | Shape | Validation |
|---|---|---|
| `name` | string | Required, non-blank |
| `description` | string | Required, non-null |
| `inputSchema` | JSON object text/value | Required, valid JSON Schema object; nested values preserved |

## LLM Call Audit Entry

Immutable cross-module value passed from provider to storage.

| Field | Shape | Nullability / rule |
|---|---|---|
| `sessionId` | string | Required, non-blank |
| `provider` | string | Required, non-blank |
| `model` | string | Required, non-blank |
| `promptTokens` | integer | Nullable when provider omits usage; otherwise non-negative |
| `completionTokens` | integer | Nullable when provider omits usage; otherwise non-negative |
| `totalTokens` | integer | Nullable when provider omits usage; otherwise non-negative |
| `success` | boolean | Required |
| `errorMessage` | bounded string | Null on success; sanitized on failure |
| `traceId` | string | Nullable; read from current MDC correlation context |
| `durationMs` | long | Required, non-negative |
| `createdAt` | timestamp | Required UTC instant |

## LlmCall Persistence Entity

`LlmCall` is the JPA representation of the audit entry.

| Column | SQLite | PostgreSQL | Constraint |
|---|---|---|---|
| `id` | INTEGER | BIGINT | Primary key, generated |
| `session_id` | VARCHAR/TEXT | VARCHAR | Not null |
| `provider` | VARCHAR/TEXT | VARCHAR | Not null |
| `model` | VARCHAR/TEXT | VARCHAR | Not null |
| `prompt_tokens` | INTEGER | INTEGER | Nullable |
| `completion_tokens` | INTEGER | INTEGER | Nullable |
| `total_tokens` | INTEGER | INTEGER | Nullable |
| `success` | BOOLEAN/INTEGER | BOOLEAN | Not null |
| `error_message` | TEXT | TEXT | Nullable |
| `trace_id` | VARCHAR/TEXT | VARCHAR(64) | Nullable |
| `duration_ms` | BIGINT/INTEGER | BIGINT | Not null |
| `created_at` | TIMESTAMP | TIMESTAMP WITH TIME ZONE | Not null |

Useful indexes: `session_id`, `trace_id`, and `created_at`. Both vendor migrations use the same
Flyway version and equivalent semantic constraints.

## Lifecycle and State Transitions

1. Validate Profile and resolve its provider name.
2. Unknown/unavailable provider: reject before an external call; no provider-attempt audit row is
   created because no provider call occurred.
3. Start timing and perform exactly one synchronous provider call.
4. Success: create one success entry, persist it, return `ChatResponse`.
5. Provider failure: sanitize the failure, create one failure entry, persist it, then rethrow the
   original provider exception.
6. Audit persistence failure: surface the persistence failure; never silently claim a completed,
   auditable call.
