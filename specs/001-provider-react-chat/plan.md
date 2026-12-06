# Implementation Plan: Provider 与 ReAct CLI 对话

**Branch**: `001-provider-react-chat` | **Date**: 2026-12-06 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `/specs/001-provider-react-chat/spec.md`

## Summary

交付一个 CLI-only 的 Provider + ReAct 纵向切片：用户通过 `oryxos chat` 选择文件系统中定义的
Agent，运行时按精确名称选择 Provider，维护进程内多轮 Session，模型可返回顺序 ToolCall，
OryxOS 通过唯一的 ToolExecutor/Sandbox 路径恰好执行一次并回填 ToolResult，直到最终回答、错误、
取消或组合动作额度耗尽。

技术方案在 Core 中建立框架无关的 Agent、Provider、Session、Tool、Audit 端口和 ReAct 引擎；
Provider 模块适配 Spring AI 同步 ChatModel 并强制关闭内部 Tool 执行；Memory 模块提供进程内
SessionStore；Tool 模块提供 Registry、WhitelistSandbox 和最小 `http_get`；CLI Channel 使用
JLine 协作式处理 Ctrl+C；Boot 只负责依赖装配和可执行入口。SQLite/JPA 和跨重启恢复留给后续
Storage Feature。

## Technical Context

**Language/Version**: Java 21

**Primary Dependencies**: Spring Boot 3.4.5（从 3.4.1 做补丁升级）、Spring AI 1.0.0、Spring AI
Alibaba 1.0.0.2、Picocli 4.7.6、JLine 3.27.1、SnakeYAML、Jackson、JDK HttpClient

**Storage**: 当前进程内 SessionStore 与 AuditStore；不使用数据库、不修改 `oryxos-storage`，保留
Boot 的 DataSource/JPA 自动配置排除

**Testing**: JUnit Jupiter 5、Spring Boot Test、项目内 ScriptedChatModel/ScriptedProviderService、
本地可控 HTTP server、可注入 Terminal/SignalSource；真实 Provider 仅用于手工 quickstart

**Target Platform**: JDK 21 可运行的 Linux、macOS 和 Windows 本地终端；核心部署目标仍为单节点
Spring Boot 可执行 JAR

**Project Type**: 九模块 Maven Reactor 中的 CLI/runtime 纵向切片

**Performance Goals**: 排除外部 Provider/Tool 等待时间后，95% 输入在 1 秒内显示 processing、结果
或明确错误；默认只保留最近 20 个完整用户轮次

**Constraints**: 同步阻塞 + Virtual Thread；不使用响应式；Provider 和每个单独 Tool 调用各消耗
一次动作额度，默认合计 10；Tool 顺序执行；Spring AI 自动 Tool 执行必须关闭；Ctrl+C 取消后不
启动新动作并等待已运行 Tool 安全结束；无 fallback、流式、并行 Tool、数据库或跨重启恢复

**Scale/Scope**: 单进程、单个活动 CLI Session、多个显式 Provider binding、每 Agent 一个有序 Tool
子集、最多 20 个完整历史轮次和每用户输入默认 10 个外部动作

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-checked after Phase 1 design.*

### Pre-design gate

| Constitution rule | Status | Plan evidence |
|---|---|---|
| JDK 21、Spring Boot 3.x、九模块、单 JAR | PASS | 保持九模块；Boot 仅在 3.4.x 内补丁升级并继续生成可执行 JAR |
| Core 不反向依赖 Provider/Tool/Channel/Boot | PASS | Provider、Tool、Session、Audit 均由 Core 定义端口，具体模块依赖 Core |
| 核心阶段产品边界 | PASS | 仅 CLI Provider/ReAct 最短链路；明确排除 Web、Scheduler、RBAC、强隔离等 |
| 统一 AgentService/ReActLoop 链路 | PASS | CliChannel 只转换输入和取消信号，调用唯一 AgentService |
| Provider 显式映射 | PASS | ProviderBinding 精确名称注册表；禁止按 ChatModel 类型推断和 fallback |
| Tool 唯一执行权 | PASS | Spring AI `internalToolExecutionEnabled(false)` + schema-only callback；仅 ToolExecutor 执行 |
| Agent 文件事实源 | PASS | 最小 AgentLoader 从 `.oryxos/agents/<name>/AGENT.md` 派生 Profile；不创建第二配置源 |
| 分阶段持久化 | PASS | 仅进程内 Session/Audit，不引入临时数据库；Storage 端口为后续替换保留 |
| 安全与可验证交付 | PASS | Sandbox 在 IO 前执行；计划包含恰好一次、顺序、额度、取消和无副作用测试 |
| 同步 + Virtual Thread，无响应式 | PASS | Provider、ReAct、Tool 全部同步；CLI 活动轮次运行于可 join 的虚拟线程 |

无宪章违规，不需要 Complexity Tracking 例外。

### Post-design gate

Phase 1 设计复核结果：

- [x] `data-model.md` 把完整用户轮次、ActionBudget、CancellationState 和调用记录定义为 Core
      领域对象，没有 Spring AI 类型泄漏。
- [x] `contracts/runtime-spi.md` 明确 Core 端口与具体模块的依赖方向。
- [x] `contracts/runtime-spi.md` 明确 Tool Schema 转换与实际执行分离，Provider callback 不可执行。
- [x] `contracts/cli-chat.md` 明确 `/quit`、Ctrl+C、错误分类和终端恢复行为。
- [x] `quickstart.md` 明确无数据库边界、天气验收、Sandbox 拒绝和跨重启状态丢失。
- [x] Web、Storage、Scheduler、长期 Memory、MCP 和企业治理未进入设计。

**Post-design result**: PASS

## Project Structure

### Documentation (this feature)

```text
specs/001-provider-react-chat/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── cli-chat.md
│   └── runtime-spi.md
├── checklists/
│   └── requirements.md
└── tasks.md                  # 由 /speckit-tasks 生成，本命令不创建
```

### Source Code (repository root)

```text
pom.xml                       # Spring Boot patch version、Spring AI/Alibaba/JLine 版本管理

oryxos-core/
├── pom.xml
└── src/
    ├── main/java/io/oryxos/core/
    │   ├── agent/
    │   │   ├── AgentRuntimeProfile.java
    │   │   ├── AgentLoader.java
    │   │   ├── ContextLoader.java
    │   │   ├── ProfileRegistry.java
    │   │   └── AgentService.java
    │   ├── provider/
    │   │   ├── ProviderService.java
    │   │   ├── ProviderRequest.java
    │   │   ├── ProviderResponse.java
    │   │   ├── ProviderBinding.java
    │   │   └── TokenUsage.java
    │   ├── session/
    │   │   ├── ChatSession.java
    │   │   ├── ConversationTurn.java
    │   │   ├── Message.java
    │   │   └── SessionStore.java
    │   ├── react/
    │   │   ├── ReActLoop.java
    │   │   ├── PromptBuilder.java
    │   │   ├── ActionBudget.java
    │   │   ├── CancellationToken.java
    │   │   └── AgentTurnResult.java
    │   ├── tool/
    │   │   ├── OryxTool.java
    │   │   ├── ToolDefinition.java
    │   │   ├── ToolRequest.java
    │   │   ├── ToolResult.java
    │   │   ├── ToolCatalog.java
    │   │   ├── Sandbox.java
    │   │   └── ToolExecutor.java
    │   └── audit/
    │       ├── AuditStore.java
    │       ├── InMemoryAuditStore.java
    │       ├── LlmCallRecord.java
    │       └── ToolInvocationRecord.java
    └── test/java/io/oryxos/core/
        ├── agent/AgentLoaderTest.java
        ├── agent/AgentServiceTest.java
        ├── react/ReActLoopTest.java
        ├── react/PromptBuilderTest.java
        ├── session/ChatSessionTest.java
        ├── tool/ToolExecutorTest.java
        └── audit/InMemoryAuditStoreContractTest.java

oryxos-provider/
├── pom.xml
└── src/
    ├── main/java/io/oryxos/provider/
    │   ├── SpringAiProviderService.java
    │   ├── ProviderModelRegistry.java
    │   ├── SpringAiMessageMapper.java
    │   ├── SchemaOnlyToolCallback.java
    │   └── config/
    │       ├── ProviderProperties.java
    │       └── ProviderConfiguration.java
    └── test/java/io/oryxos/provider/
        ├── ProviderModelRegistryTest.java
        ├── SpringAiProviderServiceTest.java
        └── ScriptedChatModel.java

oryxos-memory/
├── pom.xml
└── src/
    ├── main/java/io/oryxos/memory/
    │   └── InMemorySessionStore.java
    └── test/java/io/oryxos/memory/
        └── InMemorySessionStoreTest.java

oryxos-tool/
├── pom.xml
└── src/
    ├── main/java/io/oryxos/tool/
    │   ├── DefaultToolRegistry.java
    │   ├── WhitelistSandbox.java
    │   ├── JsonSchemaInputValidator.java
    │   └── http/
    │       ├── HttpGetTool.java
    │       └── ControlledHttpClient.java
    └── test/java/io/oryxos/tool/
        ├── DefaultToolRegistryTest.java
        ├── WhitelistSandboxTest.java
        └── http/HttpGetToolTest.java

oryxos-channel-cli/
├── pom.xml
└── src/
    ├── main/java/io/oryxos/channel/cli/
    │   ├── CliChannel.java
    │   ├── TerminalAdapter.java
    │   ├── JLineTerminalAdapter.java
    │   ├── ChatCancellationController.java
    │   └── ChatOutputFormatter.java
    └── test/java/io/oryxos/channel/cli/
        ├── CliChannelTest.java
        └── ChatCancellationControllerTest.java

oryxos-cli/
├── pom.xml
└── src/
    ├── main/java/io/oryxos/cli/
    │   ├── OryxOsCli.java
    │   └── ChatCommand.java
    └── test/java/io/oryxos/cli/
        ├── OryxOsCliTest.java
        └── ChatCommandTest.java

oryxos-boot/
├── pom.xml
└── src/
    ├── main/java/io/oryxos/boot/
    │   ├── OryxOsApplication.java
    │   ├── OryxOsRuntimeConfiguration.java
    │   └── OryxOsCliRunner.java
    ├── main/resources/application.yaml
    └── test/java/io/oryxos/boot/
        ├── OryxOsApplicationTest.java
        └── ProviderReactCliIntegrationTest.java

# 本 Feature 不修改：
oryxos-web/
oryxos-storage/
```

**Structure Decision**: Core 拥有所有稳定领域模型、端口和编排；Provider、Memory、Tool 与 CLI
Channel 模块只实现 Core 端口。`oryxos-cli` 只定义 Picocli 命令，`oryxos-boot` 作为唯一组合根聚合
实现、创建非 Web CLI 上下文并生成端到端可执行 JAR。这样既不产生 Core 反向依赖，也不把业务
规则放入 Boot。当前 DataSource/JPA 排除继续保留，Storage 模块不参与本 Feature。

## Phase 0 Decisions

完整研究与替代方案见 [research.md](research.md)。关键决策：

1. 使用 Boot 3.4.5 + Spring AI 1.0.0 + Spring AI Alibaba 1.0.0.2 的 GA 兼容组。
2. Core 使用自有 Provider DTO；Provider 适配层只调用 `ChatModel.call(Prompt)`。
3. Provider 名称显式、精确映射；未知名称直接失败，无 fallback。
4. Spring AI 内部 Tool 执行逐请求关闭，并以不可执行 schema callback 双重保护。
5. Provider 和每个 Tool 各消耗一次 ActionBudget；历史按完整用户轮次裁剪。
6. Session 与调用记录只在当前进程内，后续 Storage Feature 替换端口实现。
7. JLine signal handler 只请求取消；已运行 Tool 安全完成，ReAct join 后恢复终端。
8. 最小天气能力使用通用 `http_get`，重定向每跳重新经过 Sandbox。

## Phase 1 Design Outputs

- [data-model.md](data-model.md)：领域实体、验证、不变量、状态转换与内存生命周期。
- [contracts/cli-chat.md](contracts/cli-chat.md)：命令参数、输出分类、退出码和 Ctrl+C 行为。
- [contracts/runtime-spi.md](contracts/runtime-spi.md)：Provider、Tool、Sandbox、Session、Audit 和
  AgentService 稳定端口。
- [quickstart.md](quickstart.md)：无网络单元测试、天气端到端、失败、额度、裁剪和取消验收步骤。

## Implementation Sequencing Guidance

本文件不生成 tasks，但 `/speckit-tasks` 必须按以下依赖顺序拆分：

1. Core 领域模型、端口、ActionBudget、CancellationToken。
2. AgentLoader/ProfileRegistry 和进程内 Session/Audit 实现。
3. Provider registry、Spring AI mapper、schema-only callback 与 scripted tests。
4. ToolRegistry、Sandbox、JSON 参数校验和 `http_get`。
5. ReActLoop、PromptBuilder、ToolExecutor、AgentService 的组合测试。
6. JLine CLI Channel、ChatCommand 与取消测试。
7. Boot 组合、配置、打包后天气端到端测试和完整 Reactor 验证。

每一阶段必须先以 fake/scripted 依赖通过确定性测试，再接真实 Provider 做手工 quickstart。
