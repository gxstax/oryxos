# Introduction

OryxOS is a Java-native Agent OS runtime designed for private enterprise deployment. It gives multiple business agents a shared foundation for model access, reasoning loops, memory, tools, sessions, scheduling and audit data.

> OryxOS is currently **Pre-Alpha**. The Maven engineering skeleton builds and starts, while the runtime capabilities described below are still under implementation.

## What OryxOS provides

- A unified runtime path for CLI, REST API and scheduled triggers
- Explicit LLM provider abstraction without cloud lock-in
- An OryxOS-managed ReAct loop
- Session and long-term memory foundations
- Built-in and MCP tool integration behind one registry
- Sandbox boundaries and structured invocation records
- A Spring-native integration surface for enterprise systems

## Product boundary

OryxOS owns the runtime layer. It is not a visual workflow builder and does not model explicit multi-agent workflow graphs. Workflow products may use OryxOS as their execution backend.

## Delivery stages

- **Core:** single-node runtime and the shortest complete agent path
- **Extension:** identity, tenancy, Tool Policy, strong isolation and high availability
- **Community:** ecosystem integrations, SDKs and long-term platform capabilities
