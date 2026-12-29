<script setup>
import { withBase } from 'vitepress'
</script>

# 系统架构

OryxOS —— 一个 Agent Harness OS —— 让所有触发方式进入同一条运行链路，并把编排逻辑与可替换能力分离。五大核心能力（对接 LLM、ReAct 循环、记忆、工具体系、对外服务）都隔着稳定契约接入。

<div class="oryx-doc-diagram"><img :src="withBase('/architecture.svg')" alt="OryxOS 从接入到持久化的统一运行链路架构图"></div>

## 分层

### 接入层

CLI、REST API 和 `AgentScheduler` 只负责转换或发起请求，不实现独立的 Agent 行为。

### 引擎层

`AgentService` 是统一入口，`ReActLoop`、`PromptBuilder` 和 `ToolExecutor` 负责运行时主链路。

### 能力层

Provider、Memory 和 Tool 通过稳定契约向引擎提供能力。所有 Tool 统一经过 Registry、Sandbox 和审计链路。

### 基础设施层

Agent 定义和人工维护的上下文保存在 Workspace；运行时状态和审计记录计划保存在 SQLite。

## 不可随意变更的决策

- JDK 21 和 Spring Boot 3
- Spring MVC 同步模型与 Virtual Thread
- ReAct 循环由 OryxOS 自主管理
- 禁用 Spring AI 自动执行 Tool
- Provider 名称显式映射模型客户端
- Tool Invocation 和 LLM Call 作为持久化审计数据
