<script setup>
import { withBase } from 'vitepress'
</script>

# Architecture

OryxOS — an Agent Harness OS — keeps every trigger on one runtime path and separates orchestration from replaceable capabilities. Its five core capabilities (connect LLMs, ReAct loop, memory, tools, external service) sit behind stable contracts.

<div class="oryx-doc-diagram"><img :src="withBase('/architecture-en.svg')" alt="OryxOS architecture showing the unified path from access to persistence"></div>

## Layers

### Access

CLI, REST API and `AgentScheduler` translate or initiate requests. They do not implement separate agent behavior.

### Engine

`AgentService` is the unified entry point. `ReActLoop`, `PromptBuilder` and `ToolExecutor` own the runtime sequence.

### Capabilities

Provider, Memory and Tool services expose stable contracts to the engine. Tool implementations pass through the same registry, sandbox and audit path.

### Infrastructure

Agent definitions and human-maintained context stay in the workspace. Runtime state and audit records are planned for SQLite.

## Non-negotiable decisions

- JDK 21 and Spring Boot 3
- Synchronous Spring MVC on virtual threads
- OryxOS owns the ReAct loop
- Spring AI automatic tool execution remains disabled
- Provider names map explicitly to model clients
- Tool invocations and LLM calls become persistent audit data
