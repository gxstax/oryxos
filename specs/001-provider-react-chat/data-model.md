# Data Model: Provider 与 ReAct CLI 对话

本 Feature 的所有运行时实体均为进程内对象。跨进程持久化由后续 Storage Feature 实现，但端口和
稳定标识现在定义，避免后续修改 ReAct 行为。

## 1. AgentRuntimeProfile

表示从 Agent 目录派生的运行时配置。

| Field | Type | Required | Rules |
|---|---|---:|---|
| `name` | String | yes | 非空；在 ProfileRegistry 中唯一 |
| `instruction` | String | yes | 来自 AGENT.md 正文；不可只包含空白 |
| `providerName` | String | yes | 精确、区分大小写地引用 ProviderBinding |
| `modelId` | String | no | 空时使用 ProviderBinding 固定模型；不得模糊选择 |
| `toolNames` | ordered set of String | yes | 保持配置顺序；每项必须存在且获授权 |
| `maxActions` | integer | yes | 默认 10；必须大于 0 |
| `maxHistoryTurns` | integer | yes | 默认 20；必须大于 0 |

**Relationships**:

- 一个 Profile 引用一个 ProviderBinding。
- 一个 Profile 引用零到多个 ToolDefinition。
- 一个 ChatSession 固定关联一个 Profile，不在会话中途切换。

## 2. ProviderBinding

表示逻辑 Provider 名称和具体模型连接之间的显式绑定。

| Field | Type | Required | Rules |
|---|---|---:|---|
| `name` | String | yes | 非空、区分大小写、全局唯一 |
| `providerType` | String | yes | 用于诊断，不参与名称推断 |
| `configuredModelId` | String | yes | 每个 binding 固定一个模型配置 |
| `modelAdapter` | Provider adapter reference | yes | 由组合根显式装配 |

**Validation**:

- 空名称、完全重复名称必须在启动时失败。
- `qwen` 与 `Qwen` 是两个不同名称；两者同时存在合法但不推荐。
- 未知名称不得选择默认值或 fallback。

## 3. ChatSession

表示当前进程内的一次 CLI 对话。

| Field | Type | Required | Rules |
|---|---|---:|---|
| `sessionId` | opaque ID | yes | 当前进程内唯一 |
| `profileName` | String | yes | 创建后不可修改 |
| `state` | SessionState | yes | 见状态转换 |
| `completedTurns` | ordered deque | yes | 最多保留 `maxHistoryTurns` 个完整轮次 |
| `activeTurn` | ConversationTurn | no | 同一时间最多一个 |
| `createdAt` | instant | yes | 进程内诊断用途 |
| `lastActiveAt` | instant | yes | 每次输入或终态更新 |

### SessionState

```text
NEW → ACTIVE → CLOSING → CLOSED
             ↘ FAILED
```

- `/quit` 只在等待输入时把 ACTIVE 转为 CLOSING，再转为 CLOSED。
- 单轮失败不必关闭 Session；不可恢复的配置或终端错误才转 FAILED。
- 本 Feature 不恢复已退出进程的 Session。

## 4. ConversationTurn

一个完整用户轮次，从一条用户消息开始，包含该消息触发的全部模型和 Tool 消息。

| Field | Type | Required | Rules |
|---|---|---:|---|
| `turnId` | opaque ID | yes | Session 内唯一 |
| `userMessage` | Message | yes | 第一条事件，role=USER |
| `events` | ordered list of Message | yes | sequence 严格递增 |
| `budget` | ActionBudget | yes | 默认最大值 10 |
| `cancellation` | CancellationState | yes | 初始 ACTIVE |
| `outcome` | TurnOutcome | no | 终态时必须存在 |
| `startedAt` / `endedAt` | instant | yes/no | 终态填写 endedAt |

### TurnOutcome

- `FINAL_RESPONSE`
- `PROVIDER_ERROR`
- `ACTION_LIMIT_REACHED`
- `CANCELLED`
- `INVALID_MODEL_RESPONSE`
- `RUNTIME_ERROR`

### Turn transitions

```text
ACCEPTED
  → PROVIDER_RUNNING
      → FINAL_RESPONSE
      → TOOL_REQUESTED
          → TOOL_RUNNING
              → PROVIDER_RUNNING
              → ACTION_LIMIT_REACHED
      → PROVIDER_ERROR
  → CANCELLATION_REQUESTED
      → CANCELLING
      → CANCELLED
```

History trimming occurs only after a turn reaches a terminal outcome. The current turn plus the newest completed
turns may be used to build a Prompt; removing old history must remove an entire ConversationTurn.

## 5. Message

| Field | Type | Required | Rules |
|---|---|---:|---|
| `messageId` | opaque ID | yes | Session 内唯一 |
| `sequence` | long | yes | Session 内严格递增 |
| `role` | MessageRole | yes | SYSTEM, USER, ASSISTANT, TOOL |
| `content` | String | conditional | 最终 ASSISTANT 文本不可为空 |
| `toolRequests` | ordered list | no | 仅 ASSISTANT 可包含 |
| `toolResult` | ToolResult | no | 仅 TOOL 可包含 |
| `createdAt` | instant | yes | 诊断用途 |

**Invariants**:

- ASSISTANT 含 ToolRequest 时不是最终回答，即使同时有文本。
- ASSISTANT 无 ToolRequest 且文本为空时是无效响应。
- TOOL Message 必须引用当前轮次中已存在的 ToolRequest。
- ToolRequest 和 ToolResult 不得在历史裁剪时分离。

## 6. ProviderRequest / ProviderResponse

### ProviderRequest

| Field | Type | Required |
|---|---|---:|
| `providerName` | String | yes |
| `configuredModelId` | String | no |
| `sessionId` / `turnId` | ID | yes |
| `actionSequence` | integer | yes |
| `systemInstruction` | String | yes |
| `messages` | ordered list of Message | yes |
| `tools` | ordered list of ToolDefinition | yes |

### ProviderResponse

| Field | Type | Required | Rules |
|---|---|---:|---|
| `assistantContent` | String | no | 无 ToolRequest 时必须非空 |
| `toolRequests` | ordered list | yes | 可为空，保持模型顺序 |
| `providerName` | String | yes | 逻辑名称 |
| `actualModelId` | String | no | Provider 未返回时保持 unknown |
| `usage` | TokenUsage | yes | 字段可 unknown，不得用 0 伪造 |
| `finishReason` | String | no | 仅诊断 |

### TokenUsage

`promptTokens`、`completionTokens`、`totalTokens` 均为 nullable long。每次实际 Provider 调用单独记录，
不表示整个 Session 累计值。

## 7. ToolDefinition / ToolRequest / ToolResult

### ToolDefinition

| Field | Type | Required | Rules |
|---|---|---:|---|
| `name` | String | yes | Registry 内唯一 |
| `description` | String | yes | 提供给模型 |
| `inputSchema` | JSON Schema | yes | 参数校验事实源 |

### ToolRequest

| Field | Type | Required | Rules |
|---|---|---:|---|
| `callId` | String | yes | 原样保留模型生成 ID；当前轮次内唯一 |
| `type` | String | no | 仅诊断，不决定执行方式 |
| `toolName` | String | yes | 精确匹配 |
| `argumentsJson` | String | yes | 必须是有效 JSON 并通过 schema 校验 |
| `ordinal` | integer | yes | 保持同一响应中的顺序 |
| `state` | ToolRequestState | yes | 见状态转换 |

### ToolRequestState

```text
RECEIVED → VALIDATING → REJECTED
                     → RUNNING → SUCCEEDED
                               → FAILED
RECEIVED → SKIPPED_LIMIT
RECEIVED → SKIPPED_CANCELLED
```

- REJECTED、FAILED 都必须生成失败 ToolResult。
- 系统不自动把 FAILED 或 REJECTED 转回 RUNNING。
- 已进入 RUNNING 的 Tool 在取消时安全结束；结果不触发下一轮 Provider 调用。

### ToolResult

| Field | Type | Required |
|---|---|---:|
| `callId` | String | yes |
| `toolName` | String | yes |
| `success` | boolean | yes |
| `content` | String | no |
| `errorCode` / `errorMessage` | String | no |
| `retryable` | boolean | yes |
| `duration` | duration | yes |

## 8. ActionBudget

| Field | Type | Rules |
|---|---|---|
| `maximum` | integer | 默认 10，大于 0 |
| `consumed` | integer | 初始 0，不超过 maximum |
| `providerCalls` | integer | 每次 Provider 动作开始前 +1 |
| `toolCalls` | integer | 每个 Tool 动作开始前 +1 |

`tryConsume(PROVIDER)` 和 `tryConsume(TOOL)` 必须在实际调用前原子检查并消费。若返回 false，动作
不得开始。`consumed = providerCalls + toolCalls`。

## 9. CancellationState

```text
ACTIVE → REQUESTED → WAITING_FOR_IN_FLIGHT → CANCELLED
```

- Ctrl+C 只把状态改为 REQUESTED。
- REQUESTED 后禁止新 Provider/Tool 动作。
- 如果 Tool 已运行，转 WAITING_FOR_IN_FLIGHT 并等待其结束。
- 已运行 Provider 返回后，其结果被丢弃，不得触发 Tool 或下一轮。
- CLI 只有在 ReAct 任务 join 完成后才恢复提示符。

## 10. Invocation Records

### LlmCallRecord

包含 `recordId`、sessionId、turnId、actionSequence、providerName、actualModelId、状态、错误摘要、
TokenUsage、startedAt、duration。不得包含 API key、完整环境变量或未经控制的敏感配置。

### ToolInvocationRecord

包含 `recordId`、sessionId、turnId、actionSequence、callId、toolName、状态、错误摘要、startedAt、
duration。输入输出只保存在当前 Session 的受控消息中；调用记录不复制密钥。

两类记录仅在当前进程内保存，并通过 AuditStore 端口访问。后续 Storage Feature 实现同一端口并
增加跨重启持久化。
