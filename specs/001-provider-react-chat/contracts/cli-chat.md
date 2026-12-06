# CLI Contract: `oryxos chat`

## Purpose

定义 Provider + ReAct Feature 面向本地用户的稳定命令行为。实现可调整内部类和装配方式，但不得
改变本合同中的输入、终态语义和取消规则。

## Invocation

```text
oryxos chat --profile <agent-name> [--workspace <path>]
```

打包验收等价命令：

```text
java -jar oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar chat \
  --profile <agent-name> [--workspace <path>]
```

### Arguments

| Argument | Required | Default | Validation |
|---|---:|---|---|
| `--profile <agent-name>` | yes | none | 必须匹配工作区中的 Agent 目录 |
| `--workspace <path>` | no | current directory | 必须包含可读取的 `.oryxos/` 工作区 |
| `--help` | no | false | 输出帮助后退出，不启动 Provider |

未知参数或缺少 `--profile` 时输出 usage error，不启动 Spring runtime、Provider 或 Tool。

## Interactive flow

1. 加载 Agent，并验证 Provider 和 Tool 引用。
2. 显示 Agent 名称及“当前 Session 仅在本进程内有效”的提示。
3. 显示输入提示符并等待输入。
4. 空白输入：显示校验消息，继续等待，不调用 Provider。
5. 普通输入：在 1 秒内显示 processing 状态，然后执行本轮 ReAct。
6. 最终回答：输出回答并重新显示提示符。
7. 可恢复的 Provider/Tool/limit/cancel 结果：输出分类结果并重新显示提示符。
8. `/quit`：只在等待输入时正常关闭 Session、恢复终端并以 0 退出。

## Output categories

| Category | Required user-visible content | Session behavior |
|---|---|---|
| Final | Agent 最终回答 | 继续 |
| Cancelled | 当前轮次已取消 | 继续 |
| Configuration error | 无效 Agent、Provider 或 Tool 名称 | 启动失败 |
| Provider error | Provider 名称和受控错误摘要 | 当前轮失败，Session 可继续 |
| Tool error | 默认由模型基于失败 ToolResult 解释 | Session 继续 |
| Action limit | 已达到动作上限及配置值 | 当前轮结束，Session 可继续 |
| Invalid response | Provider 未返回文本或 ToolCall | 当前轮失败，Session 可继续 |

任何输出不得包含 API key、Authorization header、完整环境变量或未经控制的 Provider 响应体。

## Ctrl+C contract

### While waiting for input

- `/quit` 是正常退出方式。
- Ctrl+C 可以清除当前未提交输入或显示取消提示，但不得破坏终端状态。

### While a ReAct turn is active

1. 首次 Ctrl+C 把当前轮次标记为 cancellation requested。
2. 不得开始新的 Provider 或 Tool 动作。
3. 已开始的 Tool 不被强制中断；CLI 等待它安全结束。
4. 已开始的 Provider 可以返回或由其自身超时结束；返回结果不得触发 Tool 或下一轮。
5. 当前 ReAct 任务完全结束后才能恢复提示符。
6. 取消完成后不得存在该轮次触发的后台 Tool。

连续 Ctrl+C 不得重复触发 Tool 清理或产生多个取消终态。

## Exit status

| Code | Meaning |
|---:|---|
| 0 | 正常 `/quit` 或帮助/版本输出 |
| 2 | 命令参数或工作区配置错误 |
| 3 | CLI runtime 无法启动或不可恢复终端错误 |

单轮 Provider、Tool、action-limit 和 cancel 结果默认不退出整个 chat 进程，因此不产生新的进程退出码。

## Acceptance examples

### Direct answer

```text
$ oryxos chat --profile assistant
OryxOS [assistant] (in-memory session)
> 记住项目代号是 oryx
已记住。
> 项目代号是什么？
项目代号是 oryx。
> /quit
Session closed.
```

### Tool-assisted answer

```text
> 查一下北京天气并告诉我穿什么
Processing...
北京当前天气……建议……
```

用户可见输出不要求展示内部 ToolCall，但验收记录必须证明 Tool 恰好执行一次并被回填。
