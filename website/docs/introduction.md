# Introduction

OryxOS is an **Agent Harness OS** for private enterprise deployment. You publish a task in natural language — the harness decomposes it, assembles a team of agents, and the team collaborates to deliver a result.

> OryxOS is currently **Pre-Alpha**. The Maven engineering skeleton builds and starts, while the runtime capabilities described below are still under implementation.

## The north star

```text
Natural language (md) + Memory + Tool + MCP + Skill + Knowledge + Notify = One Agent
```

One directory defines an agent, one foundation runs a fleet of them — private deployment, data stays in.

## Runtime vs harness OS

An **agent runtime** runs a single agent: it calls the model, executes tools, manages context and drives the reasoning loop. An **Agent Harness OS** runs and governs a fleet of them — lifecycle, shared channels and inbound access, shared memory, tenancy and governance, and cross-node collaboration at distributed scale. OryxOS is the latter.

## Five core capabilities

1. **Connect LLMs** — a Provider abstraction over cloud and local models.
2. **ReAct loop** — an owned reasoning engine.
3. **Memory** — session memory plus long-term memory.
4. **Tools** — built-in tools plus a three-tier extension path.
5. **External service** — every capability exposed through REST.

## What OryxOS provides

- A unified runtime path for CLI, REST API and scheduled triggers
- An explicit LLM provider abstraction without cloud lock-in
- An OryxOS-managed ReAct loop
- Session and long-term memory foundations
- Built-in and MCP tool integration behind one registry
- Sandbox boundaries and structured invocation records
- A Spring-native integration surface for enterprise systems

## Product boundary

OryxOS owns the runtime layer. It is not a visual workflow builder and does not model explicit multi-agent workflow graphs. Workflow products may use OryxOS as their execution backend.

## Delivery stages

- **Stage one (current): single-node runtime kernel** — five core capabilities, config-as-agent, multi-agent coexistence, REST API and MCP.
- **Stage two (planned): distributed foundation** — stateless nodes, externalized state, multi-replica deployment.
- **Stage three (vision): cross-node agent collaboration** — A2A, cross-node discovery, delegation and reliable async collaboration.
- **Horizontal (across stages)** — multi-tenancy, SSO, full audit, tool policy, observability and web admin.

## License

Apache License 2.0.
