# Feature Specification: Controlled LLM Provider Access

**Feature Branch**: `016-lesson16-provider`

**Created**: 2026-12-27

**Status**: Draft

**Input**: User description: "第16节需求：大模型接入——为 Agent 提供一次可控、可审计、可替换供应商的模型调用能力。"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Select and Call the Intended Provider (Priority: P1)

An Agent requests one model response using its configured provider name, model, and generation
settings. The platform selects exactly the named provider and returns the provider response without
requiring the Agent to understand vendor-specific protocols.

**Why this priority**: A reliable, vendor-neutral model call is the minimum capability required by
every later Agent runtime feature.

**Independent Test**: Configure two distinguishable provider connections, request a call through one
of them, and verify only the selected provider receives the request and its response is returned.

**Acceptance Scenarios**:

1. **Given** two configured providers and an Agent profile naming the second provider, **When** the
   Agent requests a model response, **Then** only the second provider is called once.
2. **Given** an Agent profile naming an unknown provider, **When** the Agent requests a model
   response, **Then** the request fails with a clear provider-not-found error before any provider is
   called.
3. **Given** multiple registered Agent profiles, **When** a profile is requested by name, **Then**
   the exact registered profile is returned without mixing settings from another Agent.

---

### User Story 2 - Return Tool Intent Without Executing It (Priority: P2)

An Agent may advertise available tools during a model call. The platform translates the tool
metadata for the selected model and returns any resulting tool-call intent to the caller, while the
provider layer never executes the tool or starts its own tool loop.

**Why this priority**: Tool execution must remain under OryxOS policy, sandbox, and audit controls;
provider-side execution would bypass those controls and can execute a tool twice.

**Independent Test**: Submit a call containing one tool definition, capture the outbound request,
and verify the schema is present, automatic execution is disabled, and no tool implementation is
invoked.

**Acceptance Scenarios**:

1. **Given** an Agent call with an available tool, **When** the request is sent to the provider,
   **Then** the provider receives a field-for-field tool schema with automatic execution disabled.
2. **Given** a model response containing a tool-call intent, **When** the provider layer returns the
   response, **Then** the intent is preserved for the caller and no tool is executed.

---

### User Story 3 - Audit Every Model Call Outcome (Priority: P3)

An operator can trace every successful and failed model call by session, provider, model, token
usage, outcome, error reason, trace, duration, and time. A provider failure remains visible in the
audit trail even though the failure is propagated to the caller.

**Why this priority**: Persistent success and failure evidence is required for production diagnosis,
accountability, and future cost analysis.

**Independent Test**: Perform one successful call and one failing call, then read the audit store and
verify both records contain the expected outcome and correlation data.

**Acceptance Scenarios**:

1. **Given** a successful model response with usage information, **When** the call completes,
   **Then** one successful audit record is persisted with provider, model, token counts, and duration.
2. **Given** a provider timeout or runtime failure, **When** the call fails, **Then** one failed audit
   record is persisted before the original failure is propagated.
3. **Given** a provider error containing sensitive material, **When** the failure is audited, **Then**
   the stored error is sanitized and contains no credential or sensitive response content.

### Edge Cases

- A profile has a blank provider name, model name, or out-of-range temperature.
- Two profiles are registered with the same name.
- A configured provider name is duplicated.
- The provider returns no token usage information.
- Audit persistence fails after the provider returns successfully.
- The provider throws before producing any response or usage information.
- A tool definition contains nested objects, arrays, required fields, or an empty properties set.
- An error message includes an API key, authorization header, or provider response body.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST represent an Agent runtime profile containing name, description,
  identity, provider selection, tools, connector names, channels, schedules, bootstrap files, and
  runtime settings. The profile MUST NOT contain Skill bindings or notification-channel definitions.
- **FR-002**: The system MUST register multiple Agent runtime profiles and retrieve an exact profile
  by unique name. Duplicate names MUST be rejected.
- **FR-003**: The system MUST support multiple globally configured provider connections whose
  credentials are supplied only through approved secret sources.
- **FR-004**: The system MUST route each model call by an explicit provider name. It MUST NOT infer
  provider identity from implementation type or registration order.
- **FR-005**: The system MUST reject an unknown, blank, or unavailable provider before attempting an
  external call and MUST return an actionable error identifying the invalid provider name.
- **FR-006**: The system MUST perform one synchronous provider call per request using the profile's
  model and generation settings, and MUST return the provider response without starting a hidden
  retry, fallback, hedge, or tool-execution loop.
- **FR-007**: The system MUST translate available tool definitions into provider-readable schemas
  while preserving names, descriptions, types, properties, required fields, and nested structures.
  Translation MUST contain no path capable of executing a tool.
- **FR-008**: Automatic tool execution MUST be disabled for every provider call. Tool-call intents in
  provider responses MUST be returned unchanged to the caller for later controlled execution.
- **FR-009**: Every provider call MUST persist exactly one audit record for success or failure,
  including session, provider, model, available token counts, outcome, sanitized error reason,
  trace, duration, and timestamp.
- **FR-010**: A failed provider call MUST persist its failure audit before propagating the original
  failure. An audit-write failure MUST be surfaced and MUST NOT be silently discarded.
- **FR-011**: Audit records MUST be readable after process restart and use the same versioned schema
  across the supported local and enterprise deployment databases.
- **FR-012**: Default automated verification MUST use controlled provider substitutes and MUST NOT
  require external network access or real model credentials.
- **FR-013**: A separately invoked integration scenario MUST be available to validate one real
  provider call when an operator supplies credentials explicitly.

### Key Entities

- **Agent Profile**: Immutable runtime settings for one Agent, including its identity, selected
  provider/model, allowed tool names, connectors, channels, schedules, bootstrap files, and loop
  limits. It deliberately excludes Skill bindings and notification-channel definitions.
- **Provider Connection**: A globally named model-provider connection with non-secret connection
  metadata and a reference to externally supplied credentials.
- **Model Call Request**: One session-correlated request containing the selected profile, model input,
  generation settings, and optional tool schemas.
- **Model Call Result**: Provider-neutral text, usage data, and optional tool-call intents returned to
  the caller without execution.
- **LLM Call Audit**: Durable evidence of one successful or failed provider call, correlated by
  session and trace and containing provider, model, usage, outcome, sanitized error, duration, and
  time.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Across the complete automated routing suite, 100% of calls reach only the provider
  named by the selected Agent profile.
- **SC-002**: Unknown provider names are rejected before any external provider interaction in 100%
  of tested cases, with an error that names the invalid provider.
- **SC-003**: 100% of successful and failed model calls in the acceptance suite produce exactly one
  durable audit record with session, provider, model, outcome, and duration.
- **SC-004**: Tool-schema acceptance tests preserve all declared schema fields while executing zero
  tool implementations in the provider layer.
- **SC-005**: The default verification suite completes without real credentials, paid model calls,
  or external provider availability.
- **SC-006**: An operator with valid credentials can run the documented integration scenario and
  receive a non-empty model response plus a correlated successful audit record.
- **SC-007**: Audit records created through both supported deployment database modes expose the same
  required fields and success/failure semantics.

## Assumptions

- The engineering foundation from lesson 15 is present and its default quality gates pass.
- Agent-directory parsing is delivered separately; this feature provides the runtime profile model
  but does not load profiles from disk.
- Skill visibility is derived from validated Agent-directory symlinks and is not a profile field.
- Notification channels are globally registered assets and are not a profile field.
- Provider fallback, hedging, circuit breaking, cost dashboards, reasoning loops, and tool execution
  are deferred features.
- Real-provider verification is an operator-triggered integration scenario and is excluded from
  default continuous integration.
- When provider usage data is unavailable, the audit record remains valid with unavailable token
  counts represented explicitly rather than guessed.
