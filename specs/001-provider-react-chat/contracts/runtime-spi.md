# Runtime SPI Contract

本合同定义 Core 与 Provider、Tool、Memory、Channel 实现之间的稳定边界。下面的签名是语言级
设计约束，允许在实现阶段调整命名，但不得泄漏 Spring AI 类型到 Core，也不得改变执行所有权。

## Provider port

```text
ProviderService.call(ProviderRequest request) -> ProviderResponse
```

### Preconditions

- `request.providerName` 非空，并精确匹配 ProviderBinding。
- ActionBudget 已在调用前成功消费一次 PROVIDER 额度。
- CancellationToken 仍为 ACTIVE。
- messages 和 tools 保持调用方给出的顺序。

### Postconditions

- 恰好调用一个显式绑定的模型。
- 未知名称或调用失败直接返回 typed error，不 fallback。
- ProviderResponse 不包含 Spring AI 类型。
- ToolCall 仅被转换，不在 Provider 层执行。
- 每次物理模型调用产生一个进程内 LlmCallRecord。

## Provider response classification

```text
if toolRequests is not empty:
  outcome = TOOL_REQUESTED
else if assistantContent is non-blank:
  outcome = FINAL_RESPONSE
else:
  outcome = INVALID_RESPONSE
```

当文本和 ToolRequest 同时存在时，结果必须归类为 TOOL_REQUESTED。

## Tool catalog port

```text
ToolCatalog.resolve(profile, toolName) -> OryxTool | error
ToolCatalog.definitions(profile) -> ordered list<ToolDefinition>
```

- definitions 只返回当前 Profile 获授权的 Tool。
- resolve 使用精确名称。
- Agent 目录和 Skill 永远不得由该接口返回。

## OryxTool contract

```text
name() -> String
description() -> String
inputSchema() -> JSON Schema
execute(argumentsJson) -> ToolResult
```

- execute 只由 ToolExecutor 调用。
- Provider schema callback 不得委托到 execute。
- 一个 ToolRequest 的 callId 在一次执行路径上最多进入 execute 一次。

## Sandbox port

```text
Sandbox.enforce(SandboxAction action) -> allowed | SandboxViolation
```

- ToolExecutor 必须在 OryxTool.execute 之前调用。
- 拒绝时不得发生真实 IO。
- HTTP redirect 的每个目标都必须重新 enforce。

## ToolExecutor contract

```text
ToolExecutor.execute(profile, session, turn, toolRequest, budget, cancellation) -> ToolResult
```

执行顺序：

1. 检查 cancellation。
2. 消费一个 TOOL action budget；失败则返回 SKIPPED_LIMIT，且不执行。
3. 按 Profile 解析 Tool。
4. 解析并校验 JSON 参数。
5. 执行 Sandbox 校验。
6. 恰好调用一次 OryxTool.execute。
7. 产生成功或失败 ToolResult。
8. 产生一个进程内 ToolInvocationRecord。

Tool 错误不得触发系统自动重试。失败 ToolResult 返回 ReActLoop，由模型在剩余额度内决定下一步。

## SessionStore port

```text
SessionStore.create(profileName) -> ChatSession
SessionStore.get(sessionId) -> ChatSession | not found
SessionStore.save(ChatSession session) -> void
SessionStore.close(sessionId) -> void
```

本 Feature 的 InMemorySessionStore：

- 只保证当前进程内可见。
- 不做文件或数据库写入。
- 保留最近 N 个完整用户轮次。
- 后续 Storage Feature 在不修改调用方的情况下替换实现。

## AuditStore port

```text
AuditStore.record(LlmCallRecord record) -> void
AuditStore.record(ToolInvocationRecord record) -> void
AuditStore.forSession(sessionId) -> ordered list<InvocationRecord>
```

- 本 Feature 为进程内实现。
- 顺序与 action sequence 一致。
- 不记录密钥。
- token usage 不可用时保持 unknown，不写 0。

## Cancellation contract

```text
CancellationToken.request()
CancellationToken.isRequested() -> boolean
```

- signal handler 只能调用 request，不执行阻塞清理。
- Provider/Tool 动作开始前必须检查。
- Tool 已开始后不强制中断；完成后不得触发下一动作。
- ReActLoop 返回 CANCELLED 后，CLI 必须 join 当前任务再恢复提示符。

## AgentService contract

```text
AgentService.process(sessionId, userMessage, cancellationToken) -> AgentTurnResult
```

AgentTurnResult 是以下互斥终态之一：

- FinalResponse
- Cancelled
- ProviderError
- ActionLimitReached
- InvalidModelResponse
- RuntimeError

AgentService 是 CLI、未来 REST 和 Scheduler 共享的唯一入口。Channel 只负责输入、输出和取消信号，
不得复制 ReAct、Provider 或 Tool 执行逻辑。
