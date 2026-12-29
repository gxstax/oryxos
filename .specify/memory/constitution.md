<!--
Sync Impact Report
- Version change: unversioned template → 2.0.0
- Source synchronized: root CLAUDE.md Constitution and docs/TechnicalSolution.md
- Added principles: self-owned ReAct; constrained Spring AI; explicit provider routing;
  directory-defined agents and progressive skills; audit from day one; real-path sandbox;
  synchronous execution; unified Tool module
- Added sections: Technology and Persistence Constraints; Development Workflow and Quality Gates
- Removed sections: none (template placeholders replaced)
- Follow-up TODOs: none
-->

# OryxOS Constitution

## Core Principles

### I. Self-Owned ReAct Loop

OryxOS MUST implement and control its own ReAct loop. The runtime MUST NOT delegate agent
orchestration or automatic tool execution to Spring AI or another agent framework. The loop owns
model calls, tool dispatch, observations, failure handling, iteration limits, and audit boundaries.
This preserves a small, understandable kernel that can evolve without framework lock-in.

### II. Spring AI Has a Narrow Boundary

Spring AI MAY be used only for provider protocol conversion and tool JSON Schema generation.
Automatic tool execution MUST remain disabled. Model responses containing tool calls MUST return to
OryxOS, where `ReActLoop` and `ToolExecutor` apply policy, sandbox checks, execution, and audit.
Using an automatic Spring AI tool loop is a constitutional violation because it can execute tools
twice and bypass OryxOS controls.

### III. Provider Routing Is Explicit

Every configured provider name MUST map explicitly to exactly one `ChatModel`. Implementations MUST
NOT infer provider identity by scanning beans of the same type. Profiles select providers by stable
name, and unknown names MUST fail clearly. Provider adapters remain thin: select a model, perform one
synchronous call, return the response, and record the outcome.

### IV. One Directory Defines One Agent

An Agent MUST be represented by `.oryxos/agents/<name>/`, with `AGENT.md` as frontmatter plus task
instructions and optional adjacent resources. `AgentLoader.deriveProfile` derives the runtime
`Profile`; `.oryxos/profiles/` is not a configuration source. Public Skills live under
`.oryxos/skills/`, and Agent-visible Skills are selected only through validated relative symlinks in
the Agent's `skills/` directory.

Skill loading MUST use progressive disclosure: prompts receive only metadata and a local read path;
Skill bodies, references, and scripts load on demand. Skill bodies MUST NOT be preloaded, Skills MUST
NOT enter `ToolRegistry`, and no `use_skill` pseudo-tool may be introduced.

### V. Audit Is Written From Day One

Every LLM call and Tool invocation MUST produce a persistent audit record for both success and
failure. Logging alone is insufficient. Provider and Tool paths MUST preserve session/trace
correlation, duration, outcome, and a sanitized error reason. Policy-denied Tool calls remain
auditable. A failure MUST be recorded before it is propagated to the caller.

### VI. Sandbox Decisions Use Real Resources

OryxOS MUST NOT use Java `SecurityManager`. File authorization MUST validate `toRealPath()` for
existing targets and the nearest existing parent for new targets. Shell execution MUST use an exact
executable allowlist and argv forwarding without shell interpretation. HTTP and SMTP access MUST
respect their configured endpoint boundaries. Agent Skill links MUST be relative, contained, and
resolved inside `.oryxos/skills/`.

Policy and sandbox controls are independent: policy decides whether an Agent may invoke a Tool;
sandbox rules constrain which resources an allowed invocation may access. Policy permission MUST
NOT bypass the sandbox.

### VII. The Core Execution Model Is Synchronous

Core runtime code MUST use straightforward synchronous blocking calls with Java 21 Virtual Threads
for concurrency. Reactor, WebFlux, `CompletableFuture`, and application-managed thread pools MUST
NOT be introduced into the core execution path. Streaming is an explicitly deferred extension and
must not distort the core model.

### VIII. Tool Infrastructure Stays Unified

Built-in Tools, MCP clients, registry, execution governance, and sandbox integration MUST remain in
`oryxos-tool`. Agent instructions and directory loading belong to `oryxos-core` context loading, not
the Tool system. Cross-module contracts and value objects belong in `oryxos-core`; implementations
belong downstream, and module dependencies MUST remain acyclic.

## Technology and Persistence Constraints

- Production code MUST target JDK 21 and Spring Boot 3.x.
- HTTP services MUST use Spring MVC with Virtual Threads.
- The project MUST produce a Spring Boot Fat JAR and preserve the Maven multi-module build.
- SQLite is the default zero-configuration database; PostgreSQL 14+ is the deployment alternative.
- Table changes MUST use Flyway migrations in matching `db/migration/sqlite/` and
  `db/migration/postgresql/` tracks with the same version number. Existing migrations MUST NOT be
  edited after release, and `hibernate.ddl-auto` MUST remain `none`.
- Credentials MUST come from environment variables or approved Secret integration. Source,
  configuration, logs, audit errors, and tests MUST NOT contain real credentials.
- Workspace file access MUST use `WorkspaceStorage`; native execution views MUST use `nativePath`.
- Module creation or renaming requires an explicit rationale in the feature plan and synchronized
  updates to the project guide and technical solution.

## Development Workflow and Quality Gates

Every feature MUST follow the repository's spec-driven workflow: specification, clarification when
needed, implementation plan, dependency-ordered tasks, implementation, and evidence-based
verification. Public types, configuration keys, tables, endpoints, and Profile fields MUST be
traceable to approved feature artifacts.

The default build gate is `mvn clean verify` on JDK 21. Tests, Spotless with Google Java Format,
Checkstyle, SpotBugs, and Find Security Bugs MUST pass. Tests MUST NOT be disabled, weakened, or
removed to make a build green. Integration tests that require real external services MUST be tagged
and excluded from default CI while retaining a documented manual invocation.

Third-party APIs MUST be verified against the locally resolved dependency version before production
code relies on them. Security and dependency findings may be suppressed only with a documented,
reviewable reason. Every completion report MUST distinguish checks that passed, checks that failed,
and checks that were not executed.

## Governance

This Constitution governs implementation decisions and supersedes conflicting examples in course
material or historical documents. The current feature specification and acceptance tests may refine
behavior but MUST NOT silently violate constitutional principles. A conflict requires an explicit
user decision and, when principles change, a documented constitutional amendment and migration
impact.

Amendments use semantic versioning:

- MAJOR for incompatible principle removals or redefinitions.
- MINOR for new principles or materially expanded governance.
- PATCH for clarifications with no behavioral change.

Every plan and review MUST include a Constitution check. Compliance evidence includes passing build
gates, required artifact existence, prior-feature regression tests, and explicit verification of
the global invariants relevant to the feature. Guidance and implementation detail live in
`CLAUDE.md` and `docs/TechnicalSolution.md`; when those sources evolve, this document MUST be kept
synchronized without weakening its rules.

**Version**: 2.0.0 | **Ratified**: 2026-12-06 | **Last Amended**: 2026-12-27
