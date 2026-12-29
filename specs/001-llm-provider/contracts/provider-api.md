# Provider API Contract

## ProfileRegistry

- Constructed from a finite collection of validated Profiles.
- Rejects duplicate names.
- Exact lookup returns the matching Profile or a clear not-found result/exception.
- Does not load files and does not inspect `.oryxos/profiles/`.

## OryxTool metadata

The user-approved early core contract exposes only:

- `getName()`
- `getDescription()`
- `getInputSchema()`

It has no execution method in this feature. Tool execution is deferred to the Tool/ReAct features.

## LlmCallAuditRecorder

The core contract accepts one immutable `LlmCallAuditEntry` per actual provider attempt. The method
is synchronous and may throw when durable persistence fails. Implementations must not log or persist
credentials, authorization headers, or full provider response bodies.

## ProviderService

Public operation:

```text
chat(sessionId, profile, prompt) -> ChatResponse
```

Behavior:

1. Validate non-blank session ID and Profile provider/model selection.
2. Resolve exactly one `ChatModel` from the explicit name map.
3. Reject unknown names before invoking any model.
4. Copy the supplied Prompt instructions and preserve any schema-only Tool callbacks already present
   in its options while applying model and temperature and forcing `internalToolExecutionEnabled=false`.
   `ToolSchemaAdapter` is invoked by the caller (later `PromptBuilder`), not by `ProviderService`.
5. Call `ChatModel.call(Prompt)` exactly once.
6. Persist exactly one success or failure audit for that attempt.
7. Return the original provider-neutral `ChatResponse`, including Tool call intents, without
   executing a Tool.
8. On provider failure, audit first and then rethrow the original runtime exception.

No fallback, retry, hedge, circuit breaker, streaming, or automatic Tool loop is part of this
contract.

## ToolSchemaAdapter

Input: one or more `OryxTool` metadata values.

Output: Spring AI Tool callback/definition values whose name, description, and complete input JSON
schema match the source exactly.

The adapter must not retain an executable Oryx Tool reference. If Spring AI unexpectedly invokes the
schema-only callback, it fails closed and performs no Tool action.

## Provider configuration

Configuration namespace: `oryxos.providers`.

Each entry has a unique `name`, supported `type`, externalized `api-key`, and optional `base-url`.
The initial concrete type is `dashscope`. Every constructed model uses a single-attempt retry policy.
Secrets are supplied as environment/Secret placeholders and never committed as literal credentials.
