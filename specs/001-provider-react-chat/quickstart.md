# Quickstart Validation: Provider 与 ReAct CLI 对话

本指南用于在实现完成后验证 Feature，不包含完整实现代码或测试套件。

## Prerequisites

- JDK 21
- Maven 3.9+
- 一个可用的模型 Provider 账号；手工验收建议使用已配置的 Qwen/DashScope binding
- 一个不会提交到版本库的环境变量 API key
- 可访问的天气 HTTP 端点，或本地可控的天气 fixture server

本 Feature 不需要 SQLite。`oryxos-boot/src/main/resources/application.yaml` 中现有的 DataSource、
Hibernate JPA 和 JPA Repository 自动配置排除必须保留。

## 1. Build and baseline tests

```bash
mvn clean package
```

预期：九模块 Reactor 全部成功，Boot 可执行 JAR 和 CLI 产物生成。

运行本 Feature 的聚焦测试：

```bash
mvn -pl oryxos-core,oryxos-provider,oryxos-memory,oryxos-tool,oryxos-channel-cli,oryxos-cli,oryxos-boot -am test
```

必须至少覆盖：

- 两个 Provider 名称只命中被 Agent 指定的一个
- Spring AI schema callback 执行次数为 0
- 每个 ToolRequest 的实际 Tool 执行次数为 1
- 多 Tool 顺序与 ToolResult 顺序一致
- Tool 失败回填模型且系统不自动重试
- Provider + Tool 调用合计达到 10 后不再开始新动作
- 25 轮对话裁剪后只保留最近 20 个完整用户轮次
- Sandbox 拒绝后 HTTP server 收到 0 个请求
- Ctrl+C 后不开始新动作，已运行 Tool 完成后无后台任务
- 当前进程内 LLM/Tool 记录可按 Session 和 action sequence 查询

## 2. Prepare a local workspace

在临时工作目录创建最小 Agent：

```text
.oryxos/
└── agents/
    └── weather-assistant/
        └── AGENT.md
```

`AGENT.md` 至少声明：

- 唯一 Agent 名称 `weather-assistant`
- 已配置的精确 Provider 名称，例如 `qwen`
- 一个固定模型标识
- 可用 Tool `http_get`
- `max_iterations: 10`
- `max_history_turns: 20`
- 正文说明“查询天气后给出穿衣建议”

不得在 AGENT.md 中写 API key。

## 3. Configure Provider and Sandbox

通过环境变量提供凭证，例如：

```bash
export DASHSCOPE_API_KEY='<set-locally>'
```

在外部配置中显式绑定逻辑 Provider 名称 `qwen` 到一个确定的模型实例，并把天气端点 host 加入
HTTP allowlist。不得依赖 ChatModel Bean 类型推断名称。

手工验收可以使用公开天气端点；自动化测试必须使用本地 fixture server，不能依赖公网。

## 4. Start chat

```bash
java -jar oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar \
  chat --profile weather-assistant --workspace .
```

安装启动脚本后，等价用户命令为：

```bash
oryxos chat --profile weather-assistant
```

预期启动信息明确说明 Session 和调用记录只在当前进程内有效。

## 5. Validate multi-turn context

依次输入：

```text
记住我今天要骑车通勤。
我刚才说今天怎么通勤？
```

预期：第二个回答能引用“骑车通勤”，且只有配置的 Provider 被调用。

继续完成 25 个用户轮次，其中至少一个早期和一个近期轮次含 ToolCall。预期：

- Prompt 只保留最近 20 个完整用户轮次。
- ToolRequest 和对应 ToolResult 不会被拆分。
- 仍在保留范围内的事实能够被正确引用。

## 6. Validate weather Tool loop

输入：

```text
查一下北京天气并告诉我穿什么。
```

预期顺序：

1. Provider 返回 `http_get` ToolRequest。
2. OryxOS 校验参数与域名。
3. HTTP Tool 恰好执行一次。
4. ToolResult 与原 call id 关联并追加到当前轮次。
5. Provider 基于结果生成最终穿衣建议。
6. 当前进程内 audit 查询显示 Provider、Tool、Provider 三个动作的正确顺序。

## 7. Validate failure handling

### Unknown Provider

把 Agent Provider 名称改为不存在的值。预期：启动或首轮调用明确显示该名称，不调用其他 Provider。

### Denied HTTP host

请求一个不在 allowlist 的 URL。预期：

- 真实 HTTP 请求次数为 0。
- 失败 ToolResult 回填模型。
- 模型可以解释错误或选择其他 Tool。
- 系统不自动重试原调用。

### Action budget

使用 scripted Provider 持续返回 ToolRequest。默认 `max_iterations=10` 时，Provider 调用和单个 Tool
调用合计最多开始 10 次；额度耗尽后的 ToolRequest 不执行，并返回 action-limit 终态。

## 8. Validate Ctrl+C cancellation

使用测试 Tool 阻塞在可控 latch：

1. 启动天气请求并确认 Tool 已进入 RUNNING。
2. 发送一次 Ctrl+C。
3. 释放 Tool latch。

预期：

- Ctrl+C 后不再开始 Provider 或 Tool 动作。
- 已运行 Tool 安全结束。
- ToolResult 不触发下一轮 Provider。
- CLI 等待 ReAct 任务结束后恢复提示符。
- 当前轮结果为 Cancelled。
- 不存在后台 Tool 线程。

## 9. Exit and verify process-local boundary

在等待输入时执行：

```text
/quit
```

预期：退出码为 0，终端恢复正常。重新启动后，之前的 Session 和调用记录不存在；这是本 Feature
的明确边界，持久化由后续 Storage Feature 验证。

## 10. Final verification

```bash
mvn clean package
```

通过后运行 `/speckit-analyze`，检查 Constitution、Spec、Plan、Tasks 与实现是否一致。
