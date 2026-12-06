<!--
Sync Impact Report
- Version change: 1.0.0 → 2.0.0
- Modified principles:
  - VI. 持久化与审计从第一天开始 → VI. 分阶段持久化与审计闭环
  - VII. 安全约束与可验证交付 → VII. 安全约束与分阶段可验证交付
- Added sections: none
- Removed sections: none
- Follow-up TODOs:
  - Align `CLAUDE.md` persistence timing with the Storage Feature gate.
  - Align `docs/TechnicalSolution.md` and `docs/AiProgrammingGuide.md` delivery order.
-->
# OryxOS Constitution

OryxOS 是用 Java 实现的分布式 AI Agent OS——运行一群业务 Agent 的企业级底座。本宪法定义 不可违背的工程与架构铁律，凌驾于一切个人偏好与临时便利之上；所有代码、Spec、Plan 与实现 必须遵守。原则冲突时以本文件为准。

## Core Principles

### I. Java 原生单体交付与模块边界

- OryxOS **必须（MUST）**使用 JDK 21、Spring Boot 3.x 和 Maven 多模块工程，最终由
  `oryxos-boot` 生成一个可执行 JAR。
- 核心工程**必须（MUST）**维持九个模块的稳定职责：`oryxos-core`、
  `oryxos-provider`、`oryxos-memory`、`oryxos-tool`、`oryxos-channel-cli`、
  `oryxos-storage`、`oryxos-web`、`oryxos-cli`、`oryxos-boot`。
- `oryxos-core` **不得（MUST NOT）**反向依赖接入层或基础设施实现；跨模块实现
  **必须（MUST）**通过核心契约和依赖倒置连接。
- `oryxos-boot` **只能（MUST）**负责启动、依赖聚合、应用级配置和可执行 JAR 打包，
  **不得（MUST NOT）**承载业务规则。
- 新增核心模块、移动稳定职责或建立平行实现前，**必须（MUST）**由已批准的规格或
  ADR 记录理由、依赖影响和迁移方式。

理由：单体部署降低企业私有化交付成本，明确的模块边界防止核心引擎与接入、存储和
厂商实现互相耦合。

### II. 核心阶段优先与产品边界

- OryxOS **必须（MUST）**定位为企业私有部署的 Agent Runtime / Agent OS 底座，
  **不得（MUST NOT）**演变为可视化工作流编排器、显式多 Agent 工作流图或通用任务
  编排平台。
- 核心阶段**必须（MUST）**优先交付 Provider、ReAct、Memory、Tool 和 Web Service
  的最短端到端链路；认证、SSO、RBAC、多租户、完整 Tool Policy、强隔离、高可用和
  企业 IM Channel 属于扩展阶段，除非新规格明确调整范围。
- 尚未决议的 Demo 数量、CLI 命令数量、Memory 后端、Channel 范围、热加载语义和
  核心 Tool 清单，**不得（MUST NOT）**由实现者在代码中隐式决定；必须先形成规格、
  ADR 或人工决策。
- 文档和发布说明**必须（MUST）**区分“工程可构建或可启动”与“业务能力已实现”，也
  **必须（MUST）**区分应用层白名单与生产级进程隔离。

理由：核心阶段时间和容量有限，严格的产品边界可以防止治理层、编排层和长期方向挤占
运行时内核的交付资源。

### III. 统一执行链路与自主管理 ReAct

- CLI、REST API 和 `AgentScheduler` 的所有触发**必须（MUST）**进入同一个
  `AgentService`，再由 `ReActLoop`、`PromptBuilder` 和 `ToolExecutor` 完成编排；
  **不得（MUST NOT）**为不同入口建立平行执行链路。
- 每次 ReAct 运行**必须（MUST）**按顺序完成：追加用户消息、组装上下文、调用
  Provider、判断 Tool Call、校验并执行 Tool、追加 ToolResult、继续循环或返回最终结果。
- ReAct 循环**必须（MUST）**受可配置的最大迭代次数约束，默认值为 10；达到上限后
  **必须（MUST）**确定性终止。
- 核心阶段的多个 Tool Call **必须（MUST）**按顺序执行。并行 Tool、流式响应和 Agent
  间委托**不得（MUST NOT）**在没有已批准规格时进入核心链路。
- 所有入口**必须（MUST）**产生一致的 Session、LLM Call 和 Tool Invocation 行为。

理由：统一执行链路是行为一致、审计完整和故障可复现的前提；自主掌握 ReAct 循环可避免
框架隐藏关键运行时行为。

### IV. Provider 显式选择与 Tool 唯一执行权

- Provider 名称**必须（MUST）**显式映射到确定的 `ChatModel` 实例，**不得
  （MUST NOT）**通过按类型扫描 Bean 推断 Provider 身份。
- Spring AI / Spring AI Alibaba **只能（MUST）**负责模型连接、协议转换和 Tool Schema
  生成；其自动执行 Tool 的能力**必须（MUST）**被禁用。
- 每个 Tool 请求**必须（MUST）**且只能由 `ReActLoop` 和 `ToolExecutor` 执行一次。
  测试**必须（MUST）**证明不存在重复执行。
- Java 内置 Tool、Java Plugin Tool 和 MCP Tool **必须（MUST）**统一包装为
  `OryxTool`，注册到 `ToolRegistry`；核心引擎**不得（MUST NOT）**依赖 Tool 来源。
- `ToolExecutor` **必须（MUST）**在实际操作前完成参数和 Sandbox 校验，并在成功或失败
  后记录结构化调用结果。
- 核心阶段 Provider 失败**必须（MUST）**直接返回错误；Fallback、Hedge Racing 和
  Circuit Breaker 仅能由扩展阶段规格引入。

理由：显式模型映射消除多 Provider 歧义，唯一 Tool 执行权避免重复副作用，并保持引擎与
具体工具生态解耦。

### V. 文件系统事实源与渐进式上下文

- `.oryxos/agents/<name>/` **必须（MUST）**是 Agent 定义的唯一事实来源；一个目录定义
  一个 Agent。
- `AGENT.md` frontmatter **必须（MUST）**由 `AgentLoader.deriveProfile()` 派生为运行时
  `Profile`，正文**必须（MUST）**作为 Agent 指令进入系统提示词；不得维护第二份手写
  Profile YAML 事实源。
- 公共 Skill **必须（MUST）**位于 `.oryxos/skills/<name>/`，Agent 本地 `skills/` 中经过
  校验的相对软链接集合**必须（MUST）**作为绑定关系的事实来源。
- 首轮上下文**必须（MUST）**只注入已绑定 Skill 的元数据和受控读取路径；Skill 正文、
  脚本和参考资料**必须（MUST）**按需读取。
- Agent 目录和 Skill **不是（MUST NOT be treated as）**Tool，**不得（MUST NOT）**注册到
  `ToolRegistry`。
- 文件访问前**必须（MUST）**解析并校验真实路径，覆盖目录穿越和软链接逃逸。

理由：文件事实源便于人工编辑、Git 管理和备份；渐进式披露控制上下文成本，同时保持
Agent 定义和可执行能力之间的清晰边界。

### VI. 分阶段持久化与审计闭环

- Provider + ReAct Feature **可以（MAY）**只维护当前进程内的 Session、LLM Call 和 Tool
  Invocation 状态；进程退出后这些状态可以丢失，但当前进程内仍**必须（MUST）**保持消息顺序、
  调用关联、成功状态、错误和耗时可追踪。
- Provider + ReAct Feature **不得（MUST NOT）**引入临时数据库实现来提前完成持久化，也不得
  宣称具备跨重启恢复、持久化审计或生产级可追溯能力。
- 后续 Storage Feature **必须（MUST）**把 Session、`tool_invocations` 和 `llm_calls` 持久化，
  并通过跨进程重启恢复测试后，相关能力才能被视为完成。
- Storage Feature **必须（MUST）**在 Web Service、Scheduler 或任何生产可用声明之前完成；
  无状态 Invoke 端点上线前也**必须（MUST）**建立持久化的 Trace 或 Session 策略。
- 调度进入当前规格后，`scheduled_tasks` 和 `task_executions` **必须（MUST）**持久化，且定义
  来源仍为 Agent 文件，数据库只保存运行状态和执行历史。
- Agent、Bootstrap、Skill、MCP 配置、默认 Markdown Memory、日志和输出物**必须（MUST）**
  保存在文件系统；Storage Feature 完成后，运行时状态和结构化审计**必须（MUST）**保存在关系型
  存储。
- 日志**不得（MUST NOT）**充当审计数据库，也**不得（MUST NOT）**记录密钥。
- 当云端 Provider 接收 Prompt 或 ToolResult 时，产品说明**不得（MUST NOT）**宣称数据完全
  留在企业内部；只有本地 Provider 或明确的外发策略才能支持本地数据驻留声明。

理由：先用进程内状态跑通 Provider 与 ReAct 最短链路，可以降低首个纵向切片的实现范围；以
Storage Feature 作为后续强制门禁，确保 Web、调度和生产声明之前仍然形成可恢复、可查询的审计
闭环。

### VII. 安全约束与分阶段可验证交付

- Shell Tool **必须（MUST）**使用可执行文件加参数数组直接启动进程，**不得
  （MUST NOT）**接受任意 Shell 命令字符串。
- HTTP 和通知请求发出前**必须（MUST）**执行域名及网络策略检查，重定向**不得
  （MUST NOT）**绕过检查。
- 密钥**必须（MUST）**来自环境变量或已批准的 Secret 来源，**不得（MUST NOT）**写入
  Agent frontmatter、日志或版本库。
- 核心阶段 `WhitelistSandbox` **必须（MUST）**保持实现无关的 `Sandbox` 接口，且任何
  拒绝都**必须（MUST）**在实际操作前终止执行并进入失败审计路径。
- Provider + ReAct Feature 测试**必须（MUST）**覆盖：Tool 恰好执行一次、消息和 ToolResult
  顺序累积、迭代上限终止、Provider 显式选择、Sandbox 拒绝后无实际副作用，以及进程内调用
  关联完整。
- Storage Feature 测试**必须（MUST）**覆盖：Session、`tool_invocations` 和 `llm_calls` 跨进程
  重启后仍然存在，并能与原会话和调用顺序正确关联。
- Web Service 和 Scheduler 进入验收后，测试**必须（MUST）**证明 CLI、REST、Scheduler 触发
  产生一致的引擎、持久化和审计行为。
- 每个主体 User Story 完成前**必须（MUST）**通过其已批准验收场景、相关 Maven 测试，
  并运行 `/speckit-analyze` 检查 Constitution、Spec、Plan、Tasks 与实现的一致性。

理由：Agent 能触发真实副作用，安全检查必须发生在操作之前；每个 Feature 只对其已进入范围的
能力负责，但后续阶段不得绕过前一阶段定义的强制交付门禁。

## 架构与技术约束

- 执行模型**必须（MUST）**使用 Spring MVC、同步代码和 Java 21 Virtual Thread；核心链路
  **不得（MUST NOT）**引入响应式技术栈。
- 九模块的内部依赖版本**必须（MUST）**由根 `pom.xml` 的 `dependencyManagement` 统一管理，
  子模块**不得（MUST NOT）**重复声明内部模块版本。
- `oryxos-web`、`oryxos-channel-cli` 和调度入口**只能（MUST）**转换或发起请求，核心业务
  规则**必须（MUST）**位于统一引擎链路。
- `oryxos-provider`、`oryxos-memory`、`oryxos-tool` 和 `oryxos-storage` **必须（MUST）**通过
  稳定抽象向核心层提供能力；替换实现不得要求修改 ReAct 算法。
- 核心阶段的 `WhitelistSandbox` 只提供路径、可执行文件和域名白名单，**不得
  （MUST NOT）**被描述为容器、MicroVM 或多租户隔离。
- Provider + ReAct Feature 允许使用进程内状态；Storage Feature **必须（MUST）**使用 SQLite
  作为 Session 与审计的默认关系型存储，并补齐跨重启恢复。最小长期记忆默认使用 Markdown
  文件；其他后端只有在批准的规格或 ADR 中定义后才能成为发布基线。
- 核心阶段必须保持单节点、单执行链和可打包的最短部署路径；扩展能力不得破坏默认的
  单 JAR 运行方式。

## 开发流程与质量门禁

1. 产品范围以 `docs/DemandAnalysis.md` 为“做什么”的权威来源；架构实现以与需求对齐后的
   `docs/TechnicalSolution.md` 为“怎么做”的权威来源；`docs/IndustryResearch.md` 只提供定位，
   `docs/AiProgrammingGuide.md` 只规定研发协作方式。
2. 主体开发**必须（MUST）**遵循 `specify → clarify（需要时）→ plan → tasks → implement →
   analyze` 流程，并按 `Provider + ReAct → Storage → (Memory ∥ Tool) → Web Service` 的依赖
   顺序推进；Provider + ReAct 可以使用进程内状态，但后续阶段不得绕过 Storage 门禁。
3. 开始 User Story 前**必须（MUST）**确认当前批准的验收标准、模块范围和阶段边界；存在文档
   漂移时必须暂停实现并请求决策，或创建 ADR/规格记录。
4. Plan **必须（MUST）**接受人工评审，至少检查九模块边界、Memory 门面、Agent/Skill 与
   Tool 的边界、Spring AI 自动 Tool 执行禁用状态。
5. Tasks **必须（MUST）**能够追溯到明确需求和验收标准；未进入规格的扩展阶段功能不得混入
   核心阶段任务。
6. 实现完成后**必须（MUST）**运行受影响模块测试；跨模块或运行时链路变更必须运行完整
   `mvn test` 或 `mvn clean package`。失败、跳过和未验证步骤必须如实报告。
7. 小型增量可以使用普通 Issue/PR 流程，但仍**必须（MUST）**遵守本宪章的架构、安全、审计
   和验证要求。

## Governance

- 本宪章定义 OryxOS 的非协商工程原则。它高于 feature spec、plan、tasks、实现便利和临时
  开发习惯；下游产物与本宪章冲突时必须先修正冲突，或先修宪。
- 修宪**必须（MUST）**由人工明确提出或批准。提案必须说明变更理由、受影响原则、下游文档
  和代码影响、兼容性与迁移计划；AI Agent **不得（MUST NOT）**自行弱化或绕过原则。
- 每次修宪**必须（MUST）**更新顶部 Sync Impact Report、版本和最后修订日期，并检查 Spec、
  Plan、Tasks、`CLAUDE.md` 及权威文档是否需要后续同步。
- 版本遵循语义化规则：删除、重定义或不兼容地弱化原则为 MAJOR；新增原则或实质扩展治理
  要求为 MINOR；不改变语义的澄清和文字修正为 PATCH。
- 每个 PR 和 User Story 评审**必须（MUST）**检查宪章合规性。任何例外必须在合并前记录理由、
  范围、到期条件和批准人；无记录例外视为不合规。
- 运行时开发的日常指导见 `CLAUDE.md`，但其内容不得覆盖本宪章；发现冲突时必须提交修正或
  修宪提案。

**Version**: 2.0.0 | **Ratified**: 2026-12-06 | **Last Amended**: 2026-12-06
