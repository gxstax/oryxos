# Phase 0 Research: Provider 与 ReAct CLI 对话

## 1. Spring Boot、Spring AI 与 Spring AI Alibaba 版本基线

**Decision**: 将 Spring Boot 从 3.4.1 做补丁升级到 3.4.5，并固定 Spring AI 1.0.0、
Spring AI Alibaba 1.0.0.2。根 `pom.xml` 显式导入 Spring AI BOM 和 Spring AI Alibaba BOM；
Alibaba BOM 不被视为 Spring AI BOM 的替代品。

**Rationale**: Spring AI Alibaba 1.0.0.2 的源码基线是 Spring Boot 3.4.5 与 Spring AI 1.0.0。
该组合提供 GA Tool Calling API，避免在新功能中依赖已经过期且 Tool API 仍在变化的 milestone。
Spring Boot 只做 3.4.x 内的补丁升级，仍满足宪章的 Spring Boot 3.x 约束。

**Alternatives considered**:

- 保留 Boot 3.4.1，采用 Spring AI 1.0.0-M5 与 Alibaba 1.0.0-M5.1：版本对齐但使用过时
  milestone，Tool API 与 GA 差异较大，拒绝。
- Spring AI / Alibaba 1.1.x：面向 Boot 3.5.x，扩大升级范围，拒绝。
- Spring AI 2.x：Tool 自动执行语义和 API 变化更大，拒绝。

**Sources**:

- https://java2ai.com/docs/1.0.0.2/faq/
- https://raw.githubusercontent.com/alibaba/spring-ai-alibaba/v1.0.0.2/pom.xml
- https://repo1.maven.org/maven2/com/alibaba/cloud/ai/spring-ai-alibaba-bom/1.0.0.2/spring-ai-alibaba-bom-1.0.0.2.pom
- https://docs.spring.io/spring-ai/reference/1.0/upgrade-notes.html

## 2. Core 与模型框架的边界

**Decision**: `oryxos-core` 定义框架无关的 Provider 请求、响应、ToolCall、Usage 和错误契约；
`oryxos-provider` 直接适配同步 `ChatModel.call(Prompt)`。Core 不使用 `ChatClient`、Advisor、Spring
AI Agent 抽象或任何 Spring AI 类型。

**Rationale**: OryxOS 必须自行控制消息历史、动作额度、取消状态、Tool 顺序和调用追踪。将 Spring
AI 限制在 Provider 适配层，可以替换模型连接器而不修改 ReAct，并防止隐式 Advisor 或 Agent
行为进入核心循环。

**Alternatives considered**:

- 在 Core 中直接使用 `ChatModel`：形成框架耦合，拒绝。
- 用 `ChatClient` 或 Spring AI Agent 驱动循环：无法证明 OryxOS 对循环和 Tool 的唯一控制权，
  拒绝。

**Source**: https://docs.spring.io/spring-ai/docs/1.0.0/api/org/springframework/ai/chat/model/ChatModel.html

## 3. Provider 名称显式映射

**Decision**: 用 OryxOS 自有不可变注册表保存“精确 Provider 名称 → ProviderBinding”。每个 binding
显式持有 `ChatModel`、Provider 类型和固定模型标识；装配时通过配置或限定名称明确构造，禁止
根据 `ChatModel` Bean 类型、实现类或 `@Primary` 推断身份。名称精确匹配、区分大小写，空名称、
重复名称和未知名称在调用前失败，不 fallback。

**Rationale**: 多个 Provider 的 Bean 类型可能完全相同，只有显式绑定才能保证 Agent 配置稳定
命中目标模型。固定模型标识也使进程内调用追踪能够同时记录逻辑 Provider 名称和实际模型。

**Alternatives considered**:

- 自动收集 `List<ChatModel>` 后按类型猜测：存在歧义，违反宪章，拒绝。
- 未命中时选择默认 Provider：违反明确错误与无 fallback 范围，拒绝。
- 不区分大小写或自动归一化名称：隐藏配置错误，拒绝。

## 4. Tool Schema 与唯一执行权

**Decision**: Provider 适配层把 OryxTool 定义转换为 schema-only `ToolCallback`，每次构建模型请求
都显式设置 `internalToolExecutionEnabled(false)`。Schema callback 的 `call` 方法必须直接失败，
作为第二道防线。Provider 只读取 `AssistantMessage.ToolCall` 并转换为 Core ToolRequest；实际执行
只能走 `ReActLoop → ToolExecutor → Sandbox → ToolRegistry`。

**Rationale**: Spring AI 1.0 默认可内部执行 Tool。配置关闭加不可执行 callback 可以同时防止正常
路径和未来误配置造成重复副作用。

**Alternatives considered**:

- 调用 `ToolCallingManager.executeToolCalls`：绕过 OryxOS Executor 与 Sandbox，拒绝。
- 只依赖默认配置或全局开关：未来调用点可能漏配，拒绝。
- 使用 Provider 私有 JSON 协议：失去 Spring AI 的跨 Provider 协议适配，拒绝。

**Sources**:

- https://docs.spring.io/spring-ai/reference/1.0/api/tools.html
- https://docs.spring.io/spring-ai/docs/1.0.0/api/org/springframework/ai/model/tool/ToolCallingChatOptions.html
- https://docs.spring.io/spring-ai/docs/1.0.x/api/org/springframework/ai/util/json/schema/JsonSchemaGenerator.html

## 5. ToolCall 转换与 ToolResult 回填

**Decision**: 保留 `AssistantMessage.ToolCall` 的 id、name、arguments 和列表顺序。arguments 按 JSON
解析和 schema 校验。存在 ToolCall 时，先把 AssistantMessage 追加到当前完整用户轮次，再按顺序
执行 Tool，最后以与 call id/name 对应的 ToolResponseMessage 回填并发起下一次 Provider 调用。
只有“无 ToolCall 且最终文本非空”才是最终回答；文本与 ToolCall 同时存在时仍进入 Tool 阶段；
二者均无时判为无效响应。

**Rationale**: 原始 call id 和顺序是多 Tool 关联、恰好一次执行和可诊断性的基础。先保存模型请求
再保存结果，能形成模型协议要求的完整消息序列。

**Alternatives considered**:

- 按 Tool 名称关联结果：同名多次调用会歧义，拒绝。
- 并行执行同一响应中的 Tool：违反 Spec，拒绝。
- 把带 ToolCall 的文本直接当最终回答：会跳过模型要求的操作，拒绝。

**Sources**:

- https://docs.spring.io/spring-ai/docs/1.0.0/api/org/springframework/ai/chat/messages/AssistantMessage.html
- https://docs.spring.io/spring-ai/docs/1.0.0/api/org/springframework/ai/chat/messages/ToolResponseMessage.html

## 6. 迭代额度与完整用户轮次

**Decision**: 使用单一 ActionBudget，默认 10。每次 Provider 调用和每个单独 Tool 调用在开始前各
消耗一次额度；额度不足时不得开始该动作。同一响应中的 Tool 按顺序处理，额度耗尽后的请求标记
为未执行。历史默认保留最近 20 个完整用户轮次；完整轮次包含一条用户消息及其触发的全部模型
消息、ToolCall 和 ToolResult，裁剪不得拆分调用与结果。

**Rationale**: 该规则直接落实澄清结果，并使上限测试只需统计实际开始的外部动作。完整轮次裁剪
避免生成无请求对应的孤立 ToolResult。

**Alternatives considered**:

- 仅 Provider 调用计数：与已确认 Spec 不符，拒绝。
- 以单条消息裁剪：会拆分 Tool 协议消息，拒绝。

## 7. 进程内 Session 与调用追踪

**Decision**: Core 定义 `SessionStore` 与 `AuditStore` 端口；本 Feature 由 `oryxos-memory` 提供
InMemorySessionStore，由 Core 或 Memory 提供进程内调用记录实现。记录 Session、用户轮次、动作
序号、Provider/Tool、状态、错误、耗时和可用 token usage。进程退出后允许丢失；不修改
`oryxos-storage`，并保留 Boot 中 DataSource/JPA 的临时排除。

**Rationale**: 符合宪章 v2.0.0 的阶段门禁，同时为后续 Storage Feature 提供可替换端口，避免现在
引入临时数据库或以后重写 ReAct。

**Alternatives considered**:

- 在本 Feature 提前接 SQLite：违背已确认范围，拒绝。
- 把日志当审计存储：不能提供结构化关联且可能泄露密钥，拒绝。
- 直接把内存 Map 写死在 ReActLoop：阻碍后续 Storage 替换，拒绝。

## 8. CLI 组合入口与 Ctrl+C 协作式取消

**Decision**: `oryxos-cli` 保持 Picocli 命令定义，`oryxos-channel-cli` 负责终端交互；
`oryxos-boot` 作为包含所有实现模块的组合根，在 CLI 模式启动非 Web Spring 上下文并通过
Spring-aware Picocli factory 执行 `chat`。打包后的 Boot JAR 是端到端验收入口。

终端使用 JLine 3.27.1 的公共 Terminal/LineReader API。JLine 的 INT signal handler 只设置线程安全
CancellationToken，不在 signal handler 中执行阻塞操作。ReAct 在每次 Provider/Tool 动作前后检查
令牌：取消后不启动新动作；已开始的 Tool 不被强制中断，CLI 等待它安全结束并 join 当前 ReAct
任务后才恢复提示符。Provider 已在运行时允许返回或超时，但其结果在取消后不得触发 Tool 或下一轮。
`/quit` 仅在等待下一条输入时正常退出。Terminal 必须在 `finally` 中恢复。

**Rationale**: JLine 提供跨平台的公开终端与信号抽象，避免依赖 `sun.misc.Signal`。协作式取消满足
“停止后续动作、等待当前 Tool、无后台泄漏”，同时不会在未知副作用点强制中断 Tool。

**Alternatives considered**:

- `BufferedReader` 加 JVM 默认 SIGINT：无法可靠区分活动轮次取消和进程退出，拒绝。
- `sun.misc.Signal`：内部 API、可移植性差，拒绝。
- `Future.cancel(true)` 强制中断 Tool：Tool 可能在副作用中途停止，拒绝。
- 立即退出 JVM：违反无后台执行和终端恢复要求，拒绝。

**Sources**:

- https://jline.org/docs/terminal/signals/
- https://jline.org/docs/line-reader/

## 9. 最小天气 Tool 与 Sandbox

**Decision**: 本 Feature 实现通用同步 `http_get` OryxTool，用它完成天气验收，不绑定某一家天气
服务。使用 JDK HttpClient；请求前校验 scheme、真实 host 和允许域名，禁用自动重定向并对每一跳
重新校验。超时和最大响应大小可配置。自动测试使用本地可控 HTTP server，手工 quickstart 使用
部署方加入白名单的公开天气端点。

**Rationale**: 通用 HTTP Tool 与现有技术方案一致，也能复用于后续 Agent。每跳重验防止重定向
绕过域名策略；本地服务使测试不依赖公网。

**Alternatives considered**:

- 写死某天气供应商的专用 Tool：增加非核心依赖，拒绝。
- 允许 HttpClient 自动跟随重定向：可能绕过 Sandbox，拒绝。
- 测试直接访问公网天气服务：不确定且不可重复，拒绝。

## 10. 测试策略

**Decision**: 单元测试使用项目内 `ScriptedChatModel` 或 Core `ScriptedProviderService`，按队列返回
真实值对象、捕获 Prompt、计数并可注入错误。重点验证显式路由、schema callback 从不执行、Tool
恰好一次、顺序回填、失败 ToolResult 继续、组合额度、完整轮次裁剪和取消。HTTP Tool 使用本地
server；CLI 使用可注入的 Terminal 与 signal source；Boot 使用假 Provider 做无网络上下文测试。

**Rationale**: 确定性替身可以验证精确次数和顺序，不需要真实 API key，也不会因网络波动产生
不稳定测试。真实 Provider 只用于 quickstart 手工验收。

**Alternatives considered**:

- 所有测试调用真实 LLM：慢、昂贵且不可重复，拒绝。
- 深度 Mockito 链式 mock Spring AI getter：对 record/final 类型和 API 变化脆弱，拒绝。

**Sources**:

- https://docs.spring.io/spring-ai/docs/1.0.0/api/org/springframework/ai/chat/model/Generation.html
- https://docs.spring.io/spring-ai/docs/1.0.0/api/org/springframework/ai/chat/model/ChatResponse.html
