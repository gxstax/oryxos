---

description: "Dependency-ordered task list for Provider and ReAct CLI chat"
---

# Tasks: Provider 与 ReAct CLI 对话

**Input**: Design documents from `/specs/001-provider-react-chat/`

**Prerequisites**: [plan.md](plan.md), [spec.md](spec.md), [research.md](research.md),
[data-model.md](data-model.md), [contracts/](contracts/), [quickstart.md](quickstart.md)

**Tests**: 宪章和 Feature Spec 明确要求核心链路测试；每个用户故事的测试任务必须先编写并确认失败，
再开始对应实现。

**Organization**: 任务按用户故事分组。US1 交付多轮 Provider 对话 MVP；US2 增加 Tool/ReAct；US3
增加失败、额度和取消保护。每个阶段都有独立验收标准。

## Format: `[ID] [P?] [Story] Description`

- **[P]**: 前置任务完成后，可在不同文件中并行执行
- **[Story]**: 映射到 Spec 中的 US1、US2、US3
- 每项任务都包含精确文件路径；约束字段引用 `data-model.md` 中的规范定义

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: 固定兼容依赖基线并让各模块具备实现和测试所需依赖，不新增 Maven 模块。

- [ ] T001 将 Spring Boot 升级到 3.4.5，并在 `pom.xml` 集中管理 Spring AI 1.0.0、Spring AI Alibaba 1.0.0.2、JLine 3.27.1、测试依赖及两个 AI BOM
- [ ] T002 [P] 在 `oryxos-provider/pom.xml` 添加 Spring AI Core、Spring AI Alibaba Provider connector、Jackson 和测试依赖，禁止把版本写入子模块
- [ ] T003 [P] 在 `oryxos-channel-cli/pom.xml` 添加 JLine Terminal/Reader 与测试依赖，保持只依赖 `oryxos-core`
- [ ] T004 [P] 在 `oryxos-tool/pom.xml` 添加 JSON Schema 参数校验所需依赖和测试依赖，HTTP 客户端继续使用 JDK 21 API
- [ ] T005 [P] 在 `oryxos-core/pom.xml` 添加 SnakeYAML 与 JUnit/AssertJ 测试依赖，不引入 Spring AI、Provider、Tool 或 Channel 模块
- [ ] T006 [P] 在 `oryxos-memory/pom.xml` 添加进程内 SessionStore 合同测试依赖，保持只依赖 `oryxos-core`
- [ ] T007 调整 `oryxos-cli/pom.xml` 与 `oryxos-boot/pom.xml` 的命令模块和组合根依赖，使 Boot JAR 可在非 Web 模式执行 Picocli `chat`，且不形成 CLI→Boot 反向依赖

**Checkpoint**: Maven 能解析 GA 依赖组合，九模块结构和内部版本管理保持不变。

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: 建立三个用户故事共同依赖的 Core 领域模型、端口、Agent 文件加载和进程内 Store。

**⚠️ CRITICAL**: 本阶段完成前不得开始任何用户故事实现。

### Tests first

- [ ] T008 [P] 编写 Profile/Provider 约束失败测试于 `oryxos-core/src/test/java/io/oryxos/core/agent/AgentRuntimeProfileTest.java` 和 `oryxos-core/src/test/java/io/oryxos/core/provider/ProviderBindingTest.java`，覆盖 `data-model.md` 的 `AgentRuntimeProfile.name/instruction/providerName/modelId/toolNames/maxActions/maxHistoryTurns` 与 `ProviderBinding.name/providerType/configuredModelId/modelAdapter`
- [ ] T009 [P] 编写 Session、完整用户轮次和消息不变量测试于 `oryxos-core/src/test/java/io/oryxos/core/session/ChatSessionTest.java`，覆盖 `data-model.md` 的 `ChatSession.sessionId/profileName/state/completedTurns/activeTurn/createdAt/lastActiveAt`、`ConversationTurn.turnId/userMessage/events/budget/cancellation/outcome/startedAt/endedAt` 和 `Message.messageId/sequence/role/content/toolRequests/toolResult/createdAt`
- [ ] T010 [P] 编写 Provider、Tool、动作额度和审计 DTO 合同测试于 `oryxos-core/src/test/java/io/oryxos/core/CoreContractTest.java`，覆盖 `data-model.md` 的 `ProviderRequest.providerName/configuredModelId/sessionId/turnId/actionSequence/systemInstruction/messages/tools`、`ProviderResponse.assistantContent/toolRequests/providerName/actualModelId/usage/finishReason`、`TokenUsage.promptTokens/completionTokens/totalTokens`、`ToolDefinition.name/description/inputSchema`、`ToolRequest.callId/type/toolName/argumentsJson/ordinal/state`、`ToolResult.callId/toolName/success/content/errorCode/errorMessage/retryable/duration`、`ActionBudget.maximum/consumed/providerCalls/toolCalls`、`CancellationState.state`、`LlmCallRecord.recordId/sessionId/turnId/actionSequence/providerName/actualModelId/status/error/usage/startedAt/duration` 和 `ToolInvocationRecord.recordId/sessionId/turnId/actionSequence/callId/toolName/status/error/startedAt/duration`

### Core models and ports

- [ ] T011 [P] 实现 `data-model.md` 的 `AgentRuntimeProfile.name/instruction/providerName/modelId/toolNames/maxActions/maxHistoryTurns` 与 `ProviderBinding.name/providerType/configuredModelId/modelAdapter` 于 `oryxos-core/src/main/java/io/oryxos/core/agent/AgentRuntimeProfile.java` 和 `oryxos-core/src/main/java/io/oryxos/core/provider/ProviderBinding.java`
- [ ] T012 [P] 实现 `data-model.md` 的 `ProviderRequest.providerName/configuredModelId/sessionId/turnId/actionSequence/systemInstruction/messages/tools`、`ProviderResponse.assistantContent/toolRequests/providerName/actualModelId/usage/finishReason` 与 `TokenUsage.promptTokens/completionTokens/totalTokens`，并定义 ProviderService 端口于 `oryxos-core/src/main/java/io/oryxos/core/provider/`
- [ ] T013 [P] 实现 `data-model.md` 的 `ToolDefinition.name/description/inputSchema`、`ToolRequest.callId/type/toolName/argumentsJson/ordinal/state`、`ToolResult.callId/toolName/success/content/errorCode/errorMessage/retryable/duration`，并定义 OryxTool、ToolCatalog、Sandbox 端口于 `oryxos-core/src/main/java/io/oryxos/core/tool/`
- [ ] T014 实现 `data-model.md` 的 `ChatSession.sessionId/profileName/state/completedTurns/activeTurn/createdAt/lastActiveAt` 与 `ConversationTurn.turnId/userMessage/events/budget/cancellation/outcome/startedAt/endedAt` 于 `oryxos-core/src/main/java/io/oryxos/core/session/ChatSession.java` 和 `oryxos-core/src/main/java/io/oryxos/core/session/ConversationTurn.java`
- [ ] T015 实现 `data-model.md` 的 `Message.messageId/sequence/role/content/toolRequests/toolResult/createdAt` 和完整轮次原子裁剪规则于 `oryxos-core/src/main/java/io/oryxos/core/session/Message.java` 及 `oryxos-core/src/main/java/io/oryxos/core/session/ChatSession.java`
- [ ] T016 实现 `data-model.md` 的 `ActionBudget.maximum/consumed/providerCalls/toolCalls`、`CancellationState.state` 与互斥 AgentTurnResult 终态于 `oryxos-core/src/main/java/io/oryxos/core/react/ActionBudget.java`、`CancellationToken.java` 和 `AgentTurnResult.java`
- [ ] T017 实现 `data-model.md` 的 `LlmCallRecord.recordId/sessionId/turnId/actionSequence/providerName/actualModelId/status/error/usage/startedAt/duration` 与 `ToolInvocationRecord.recordId/sessionId/turnId/actionSequence/callId/toolName/status/error/startedAt/duration`，以及 AuditStore/InMemoryAuditStore 于 `oryxos-core/src/main/java/io/oryxos/core/audit/`
- [ ] T018 实现 AGENT.md frontmatter/body 解析、默认 10 动作/20 完整轮次、Profile 唯一性和 Bootstrap 上下文加载于 `oryxos-core/src/main/java/io/oryxos/core/agent/AgentLoader.java`、`ProfileRegistry.java`、`ContextLoader.java`，并完成 `oryxos-core/src/test/java/io/oryxos/core/agent/AgentLoaderTest.java`
- [ ] T019 实现 SessionStore 端口和进程内实现于 `oryxos-core/src/main/java/io/oryxos/core/session/SessionStore.java`、`oryxos-memory/src/main/java/io/oryxos/memory/InMemorySessionStore.java`，并完成 `oryxos-memory/src/test/java/io/oryxos/memory/InMemorySessionStoreTest.java`
- [ ] T020 运行 Foundational 测试并修复所有失败，目标文件为 `oryxos-core/pom.xml` 与 `oryxos-memory/pom.xml`，确保 Core 不出现 Spring AI 类型或反向模块依赖

**Checkpoint**: Core 端口、领域不变量、Agent 文件加载和进程内 Store 可独立测试，所有 User Story 可在其上开发。

---

## Phase 3: User Story 1 - 使用指定 Provider 进行多轮对话 (Priority: P1) 🎯 MVP

**Goal**: 用户可通过 `oryxos chat` 使用 Agent 指定的唯一 Provider 完成多轮对话，未知 Provider
明确失败，历史按 20 个完整用户轮次裁剪。

**Independent Test**: 注入两个 ScriptedChatModel，启动 CLI 并完成 25 轮对话；断言只调用指定
Provider，保留最近 20 个完整轮次，前文引用正确，未知名称不 fallback。

### Tests for User Story 1

- [ ] T021 [P] [US1] 编写显式名称、重复/空名称、区分大小写、未知名称和无 fallback 测试于 `oryxos-provider/src/test/java/io/oryxos/provider/ProviderModelRegistryTest.java`
- [ ] T022 [P] [US1] 编写同步 direct-answer、usage unknown/known、Provider 错误和单模型命中测试于 `oryxos-provider/src/test/java/io/oryxos/provider/SpringAiProviderServiceTest.java`，并添加 `oryxos-provider/src/test/java/io/oryxos/provider/ScriptedChatModel.java`
- [ ] T023 [P] [US1] 编写无 Tool 最终回答、空响应和 Prompt 顺序测试于 `oryxos-core/src/test/java/io/oryxos/core/react/ReActLoopDirectAnswerTest.java` 与 `oryxos-core/src/test/java/io/oryxos/core/react/PromptBuilderTest.java`
- [ ] T024 [P] [US1] 编写 25 轮对话、20 完整轮次裁剪和进程内 Session 关联测试于 `oryxos-core/src/test/java/io/oryxos/core/agent/AgentServiceMultiTurnTest.java`
- [ ] T025 [P] [US1] 编写 `--profile`、`--workspace`、空输入、`/quit` 和输出合同测试于 `oryxos-channel-cli/src/test/java/io/oryxos/channel/cli/CliChannelTest.java` 和 `oryxos-cli/src/test/java/io/oryxos/cli/ChatCommandTest.java`
- [ ] T026 [P] [US1] 编写无网络 Boot 组合测试于 `oryxos-boot/src/test/java/io/oryxos/boot/ProviderChatIntegrationTest.java`，使用 fake Provider 验证打包入口进入唯一 AgentService

### Implementation for User Story 1

- [ ] T027 [P] [US1] 实现不可变显式 Provider 注册表和启动校验于 `oryxos-provider/src/main/java/io/oryxos/provider/ProviderModelRegistry.java` 与 `oryxos-provider/src/main/java/io/oryxos/provider/config/ProviderProperties.java`
- [ ] T028 [P] [US1] 实现 Core Message/Usage 与 Spring AI Prompt/ChatResponse 的 direct-answer 映射及同步 ProviderService 于 `oryxos-provider/src/main/java/io/oryxos/provider/SpringAiMessageMapper.java` 和 `SpringAiProviderService.java`
- [ ] T029 [P] [US1] 实现仅含 Provider 路径的 PromptBuilder 和 ReActLoop 最终回答分类于 `oryxos-core/src/main/java/io/oryxos/core/react/PromptBuilder.java` 和 `ReActLoop.java`
- [ ] T030 [US1] 实现 Session 创建、用户消息追加、完整轮次完成与保存的 AgentService 于 `oryxos-core/src/main/java/io/oryxos/core/agent/AgentService.java`
- [ ] T031 [US1] 实现 CLI 输入循环和 Picocli chat 命令于 `oryxos-channel-cli/src/main/java/io/oryxos/channel/cli/CliChannel.java`、`oryxos-channel-cli/src/main/java/io/oryxos/channel/cli/TerminalAdapter.java`、`oryxos-cli/src/main/java/io/oryxos/cli/ChatCommand.java`，并在 `oryxos-cli/src/main/java/io/oryxos/cli/OryxOsCli.java` 注册子命令
- [ ] T032 [US1] 在 `oryxos-boot/src/main/java/io/oryxos/boot/OryxOsCliRunner.java` 和 `OryxOsRuntimeConfiguration.java` 装配非 Web CLI runtime，并运行 US1 聚焦测试确认 MVP 独立通过

**Checkpoint**: US1 可独立演示多轮对话和显式 Provider 路由，不依赖 Tool、数据库或真实网络。

---

## Phase 4: User Story 2 - 通过 Tool 完成 ReAct 推理 (Priority: P2)

**Goal**: 模型可以请求一个或多个已授权 Tool；OryxOS 顺序、恰好一次执行并回填 ToolResult，
天气场景最终给出基于真实结果的回答。

**Independent Test**: Scripted Provider 返回天气 ToolCall；本地 HTTP fixture 返回确定数据；断言
Schema callback 从未执行、HTTP 副作用一次、ToolResult id/name/order 正确、下一次模型调用可见结果。

### Tests for User Story 2

- [ ] T033 [P] [US2] 编写 Tool 授权、精确名称和顺序定义测试于 `oryxos-tool/src/test/java/io/oryxos/tool/DefaultToolRegistryTest.java`
- [ ] T034 [P] [US2] 编写路径/域名拒绝、逐跳重定向复检和拒绝后零 IO 测试于 `oryxos-tool/src/test/java/io/oryxos/tool/WhitelistSandboxTest.java`
- [ ] T035 [P] [US2] 编写 HTTP success/error/timeout/empty/oversize、JSON 参数校验和恰好一次请求测试于 `oryxos-tool/src/test/java/io/oryxos/tool/http/HttpGetToolTest.java`
- [ ] T036 [P] [US2] 编写 `internalToolExecutionEnabled(false)`、schema-only callback 调用次数为 0、ToolCall id/name/arguments/order 保留测试于 `oryxos-provider/src/test/java/io/oryxos/provider/SpringAiToolMappingTest.java`
- [ ] T037 [P] [US2] 编写 ToolExecutor 参数失败、安全拒绝、成功和同一 callId 恰好执行一次测试于 `oryxos-core/src/test/java/io/oryxos/core/tool/ToolExecutorTest.java`
- [ ] T038 [P] [US2] 编写单/多 Tool 顺序执行、AssistantMessage→ToolResult→下一 Prompt 累积测试于 `oryxos-core/src/test/java/io/oryxos/core/react/ReActLoopToolTest.java`
- [ ] T039 [P] [US2] 编写本地天气 fixture 的 Boot 端到端测试于 `oryxos-boot/src/test/java/io/oryxos/boot/ProviderReactWeatherIntegrationTest.java`

### Implementation for User Story 2

- [ ] T040 [P] [US2] 实现 DefaultToolRegistry 和 JSON Schema 参数校验于 `oryxos-tool/src/main/java/io/oryxos/tool/DefaultToolRegistry.java` 和 `JsonSchemaInputValidator.java`
- [ ] T041 [P] [US2] 实现 WhitelistSandbox、禁用自动重定向并逐跳复检的 HTTP client 与通用 `http_get` 于 `oryxos-tool/src/main/java/io/oryxos/tool/WhitelistSandbox.java`、`oryxos-tool/src/main/java/io/oryxos/tool/http/ControlledHttpClient.java`、`HttpGetTool.java`
- [ ] T042 [P] [US2] 实现不可执行 SchemaOnlyToolCallback、ToolCallingChatOptions 显式关闭内部执行和 ToolResponseMessage 映射于 `oryxos-provider/src/main/java/io/oryxos/provider/SchemaOnlyToolCallback.java`、`SpringAiMessageMapper.java`、`SpringAiProviderService.java`
- [ ] T043 [US2] 实现参数→Sandbox→OryxTool→ToolResult→Audit 的唯一 ToolExecutor 路径于 `oryxos-core/src/main/java/io/oryxos/core/tool/ToolExecutor.java`
- [ ] T044 [US2] 扩展 ReActLoop 处理顺序 ToolCall、回填成功 ToolResult 并继续 Provider 推理于 `oryxos-core/src/main/java/io/oryxos/core/react/ReActLoop.java`，完成天气集成测试

**Checkpoint**: US2 可用 Scripted Provider 和本地天气 fixture 独立证明完整 ReAct Tool 闭环，US1 仍保持通过。

---

## Phase 5: User Story 3 - 可预测地处理失败和循环终止 (Priority: P3)

**Goal**: Provider/Tool 失败、安全拒绝、动作额度耗尽和 Ctrl+C 都产生确定终态，无 fallback、无
自动 Tool 重试、无未授权副作用、无后台 Tool 泄漏。

**Independent Test**: 分别注入 Provider 失败、未知 Tool、参数错误、Sandbox 拒绝、Tool 失败、
持续 ToolCall 和阻塞 Tool；验证失败回填、组合额度 10、取消后不启动新动作且等待 Tool 安全结束。

### Tests for User Story 3

- [ ] T045 [P] [US3] 编写 Provider 调用失败、未知名称、空响应和无 fallback 终态测试于 `oryxos-core/src/test/java/io/oryxos/core/react/ReActLoopProviderFailureTest.java`
- [ ] T046 [P] [US3] 编写失败 ToolResult 回填、模型可恢复和系统不自动重试测试于 `oryxos-core/src/test/java/io/oryxos/core/react/ReActLoopToolFailureTest.java`
- [ ] T047 [P] [US3] 编写 Provider 与单个 Tool 分别计数、额度耗尽于多 Tool 中途停止和上限后零新调用测试于 `oryxos-core/src/test/java/io/oryxos/core/react/ActionBudgetTest.java`
- [ ] T048 [P] [US3] 编写 cancellation requested、已运行 Tool 安全结束、结果不触发下一轮和 ReAct join 测试于 `oryxos-core/src/test/java/io/oryxos/core/react/ReActCancellationTest.java`
- [ ] T049 [P] [US3] 编写 JLine INT signal、重复 Ctrl+C 幂等、终端 finally 恢复和 `/quit` 区分测试于 `oryxos-channel-cli/src/test/java/io/oryxos/channel/cli/ChatCancellationControllerTest.java`
- [ ] T050 [P] [US3] 编写 final/cancel/config/provider/tool/limit 输出分类和退出码测试于 `oryxos-channel-cli/src/test/java/io/oryxos/channel/cli/ChatOutputFormatterTest.java` 和 `oryxos-cli/src/test/java/io/oryxos/cli/ChatCommandFailureTest.java`
- [ ] T051 [P] [US3] 编写进程内 LLM/Tool 记录按 Session/action sequence 关联且无密钥测试于 `oryxos-core/src/test/java/io/oryxos/core/audit/InMemoryAuditStoreContractTest.java`
- [ ] T052 [P] [US3] 编写阻塞 Tool 的 Boot 取消与无后台线程集成测试于 `oryxos-boot/src/test/java/io/oryxos/boot/ProviderReactCancellationIntegrationTest.java`

### Implementation for User Story 3

- [ ] T053 [P] [US3] 完成 Provider 异常、usage unknown、无效响应和无 fallback 映射于 `oryxos-provider/src/main/java/io/oryxos/provider/SpringAiProviderService.java` 与 `SpringAiMessageMapper.java`
- [ ] T054 [US3] 完成失败 ToolResult 回填、组合 ActionBudget、额度不足跳过剩余 Tool 和 typed 终态于 `oryxos-core/src/main/java/io/oryxos/core/react/ReActLoop.java`、`ActionBudget.java` 和 `oryxos-core/src/main/java/io/oryxos/core/tool/ToolExecutor.java`
- [ ] T055 [P] [US3] 实现 JLine INT handler、协作式 CancellationToken、等待已运行 Tool 和终端恢复于 `oryxos-channel-cli/src/main/java/io/oryxos/channel/cli/JLineTerminalAdapter.java` 和 `ChatCancellationController.java`
- [ ] T056 [US3] 实现 CLI 分类输出、取消后恢复提示符和不可恢复启动错误退出码于 `oryxos-channel-cli/src/main/java/io/oryxos/channel/cli/ChatOutputFormatter.java`、`CliChannel.java` 和 `oryxos-cli/src/main/java/io/oryxos/cli/ChatCommand.java`，运行 US3 聚焦测试

**Checkpoint**: US1、US2、US3 全部独立验收通过，所有已确认失败和取消路径有确定结果。

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: 完成真实装配、配置安全、权威文档同步和完整 Reactor 验证。

- [ ] T057 [P] 在 `oryxos-boot/src/main/resources/application.yaml` 添加显式 Provider binding、workspace、动作/历史默认值、HTTP allowlist/timeout/size 配置，保留现有 DataSource/JPA 三项排除并只使用环境变量占位符引用密钥
- [ ] T058 [P] 同步宪章 v2.0.0 的 Storage Feature 门禁和 `Provider + ReAct → Storage` 顺序到 `CLAUDE.md`
- [ ] T059 [P] 同步分阶段持久化、Boot 3.4.5/Spring AI 版本组和实施顺序到 `docs/TechnicalSolution.md` 与 `docs/AiProgrammingGuide.md`
- [ ] T060 [P] 更新 `README.md` 与 `oryxos-boot/README.md`，仅把已验证的 CLI Provider/ReAct 能力标为可用，并记录进程内状态和云端数据外发边界
- [ ] T061 执行安全复核并补齐测试于 `oryxos-tool/src/test/java/io/oryxos/tool/WhitelistSandboxTest.java` 和 `oryxos-core/src/test/java/io/oryxos/core/audit/InMemoryAuditStoreContractTest.java`，验证重定向不能绕过、拒绝无 IO、日志/记录无密钥
- [ ] T062 按 `specs/001-provider-react-chat/quickstart.md` 完成打包后 direct-answer、天气 Tool、额度、历史裁剪和 Ctrl+C 验收，并把任何环境限制记录到该文件的验证备注
- [ ] T063 运行 `mvn clean package` 验证九模块 Reactor、Boot Fat JAR 和 CLI 版本输出，修复失败但不得启用 DataSource/JPA 或修改 `oryxos-web`、`oryxos-storage`

**Checkpoint**: Feature 满足 Spec、Plan、Contracts、Quickstart 和宪章 v2.0.0，准备执行 `/speckit-analyze`。

---

## Dependencies & Execution Order

### Phase Dependencies

```text
Phase 1 Setup
    ↓
Phase 2 Foundational
    ↓
Phase 3 US1 Provider multi-turn MVP
    ↓
Phase 4 US2 Tool/ReAct loop
    ↓
Phase 5 US3 failure/budget/cancellation
    ↓
Phase 6 Polish + full verification
```

- **Phase 1** 无依赖。
- **Phase 2** 依赖 Phase 1，阻塞全部用户故事。
- **US1** 依赖 Foundational，交付可独立运行的 Provider 多轮对话 MVP。
- **US2** 产品流程依赖 US1 的 Provider/Session 基线；其 Tool/Sandbox 单元任务可在 Foundational
  后提前并行，但故事完成必须通过 US1。
- **US3** 的 Provider 失败子集依赖 US1，Tool 失败和取消集成依赖 US2；完整故事在 US2 后验收。
- **Polish** 依赖所有计划交付的故事完成。

### User Story Dependencies

- **US1 (P1)**: Foundational → US1；不依赖 US2/US3。
- **US2 (P2)**: Foundational + US1 → US2；通过 scripted Provider 可单独验证 Tool 闭环。
- **US3 (P3)**: Foundational + US1 + US2 → US3；各错误测试可独立运行，最终集成依赖前两故事。

### Within Each User Story

1. 先完成本故事全部测试任务，并确认至少一个关键测试失败。
2. 领域模型/适配器在服务和编排之前完成。
3. Provider/Tool/Terminal 单模块测试通过后再接 ReAct。
4. Core 编排通过后再接 CLI 和 Boot 集成。
5. 到达 Checkpoint 时运行本故事聚焦测试，并重新运行既有故事回归测试。

## Parallel Opportunities

- T002–T006 可在 T001 完成后并行修改不同模块 POM。
- T008–T010 可并行编写三个 Foundational 测试组。
- T011–T013 可并行实现 Profile/Provider/Tool 基础类型。
- T021–T026 可并行编写 US1 各模块测试；T027–T029 可并行实现 Provider 与 Core direct path。
- T033–T039 可并行编写 US2 测试；T040–T042 可并行实现 Registry、HTTP/Sandbox、Spring AI Tool adapter。
- T045–T052 可并行编写 US3 错误、额度、取消、输出和审计测试；T053、T055 可并行实现 Provider 错误和 Terminal 取消。
- T057–T060 可并行更新配置与不同文档文件。

## Parallel Example: User Story 1

```text
并行测试：T021 Provider registry、T022 Provider adapter、T023 ReAct direct、T024 multi-turn、
          T025 CLI contract、T026 Boot integration
并行实现：T027 explicit registry、T028 Spring AI adapter、T029 PromptBuilder/ReAct direct
汇合任务：T030 AgentService → T031 CLI → T032 Boot MVP checkpoint
```

## Parallel Example: User Story 2

```text
并行测试：T033 registry、T034 sandbox、T035 HTTP、T036 Spring AI Tool mapping、
          T037 ToolExecutor、T038 ReAct Tool、T039 weather integration
并行实现：T040 registry/validator、T041 sandbox/http_get、T042 schema callback/mapper
汇合任务：T043 ToolExecutor → T044 ReAct Tool checkpoint
```

## Parallel Example: User Story 3

```text
并行测试：T045 provider error、T046 Tool failure、T047 budget、T048 core cancellation、
          T049 terminal signal、T050 output、T051 audit、T052 Boot cancellation
并行实现：T053 Provider error mapping、T055 JLine cancellation
汇合任务：T054 ReAct failure/budget → T056 CLI checkpoint
```

---

## Implementation Strategy

### MVP First: User Story 1

1. 完成 Phase 1 Setup。
2. 完成 Phase 2 Foundational。
3. 完成 Phase 3 US1。
4. 停止并独立验证：两个 Provider 显式路由、25 轮对话、20 完整轮次裁剪、未知 Provider 无
   fallback、CLI `/quit`。
5. US1 通过后再进入 Tool 实现，避免同时调试模型协议和副作用链路。

### Incremental Delivery

1. **US1**：Provider + 多轮 CLI，形成无 Tool MVP。
2. **US2**：增加 schema-only Tool Calling、Sandbox、http_get 和天气闭环。
3. **US3**：增加错误恢复、动作额度、Ctrl+C 和进程内审计完整性。
4. **Polish**：真实配置、文档、quickstart、安全复核和完整打包。

每个故事完成后都必须保留前一故事测试通过，不得用后续功能作为前一故事的验收前提。

### Before Implementation

生成本任务列表后按用户指定顺序执行：

```text
/speckit-analyze
/speckit-implement
```

`/speckit-analyze` 发现的 Constitution、Spec、Plan、Tasks 不一致必须先修复，之后才能执行实现。

## Notes

- `[P]` 仅表示在其前置任务完成后可修改不同文件并行执行，不表示跨阶段跳过依赖。
- 所有 User Story 任务都带 `[US1]`、`[US2]` 或 `[US3]` 标签；Setup、Foundational、Polish 不带。
- 本 Feature 禁止修改 `oryxos-web` 和 `oryxos-storage`，禁止启用数据库自动配置。
- Spring AI Tool callback 只能承载 schema；任何能触发真实 Tool 的 callback 都视为宪章违规。
- 每个 Checkpoint 都必须记录实际测试结果；失败或跳过必须如实报告。
