<p align="center">
  <img src="docs/images/oryxos-logo.svg" alt="OryxOS Logo" width="240">
</p>

<div align="center">

# OryxOS

**企业可控的 Java 原生 Agent OS**

面向私有部署场景，为多个业务 Agent 提供统一的模型接入、运行时、记忆、工具、安全与审计能力。

[项目定位](#项目定位) · [核心能力](#核心能力) · [架构设计](#架构设计) · [路线图](#路线图) · [设计文档](#设计文档)

</div>

> [!IMPORTANT]
> OryxOS 当前处于 **Pre-Alpha / 设计阶段**。仓库目前以需求分析、行业研究、技术方案和 AI 编程指南为主，尚未提供可运行的软件发行版。下文描述的是项目目标与规划能力，不代表已经实现。

## 为什么需要 OryxOS

企业将 AI Agent 从 Demo 推向生产环境时，真正困难的通常不再是调用一次大模型，而是如何让多个 Agent 在现有基础设施中长期、安全、可控地运行：

- 不同业务重复建设模型、渠道、工具、记忆和会话能力
- 企业数据需要留在可控基础设施中，并满足审计与合规要求
- Agent 需要安全访问文件、Shell、HTTP、MCP 和企业内部系统
- 云端模型、本地模型及不同供应商之间需要灵活切换
- Agent 的配置、知识和 Skill 需要成为可审查、可迁移的企业资产
- Java 企业需要复用既有 Spring、运维、监控和安全体系，而不是维护额外的 Python/Node.js 底座

OryxOS 希望补齐 Java 生态中的这一层：不是再造一个聊天机器人，而是构建一个可以承载多个业务 Agent 的统一运行底座。

## 项目定位

OryxOS 是一个面向企业私有部署的 **Distributed AI Agent OS**。它计划部署在企业自己的服务器或 Kubernetes 集群中，为不同业务 Agent 共享以下基础能力：

- Channel 接入
- LLM Provider 路由
- ReAct 执行引擎
- Session 与长期记忆
- Tool 与 MCP 调用
- Workspace 与 Skill 管理
- Sandbox 与 Tool Policy
- 身份、权限、审计和可观测性

OryxOS 的定位边界：

| OryxOS 是什么 | OryxOS 不是什么 |
| --- | --- |
| 多 Agent 的统一运行时与治理底座 | 单一用途聊天机器人 |
| 企业系统和 Agent 之间的基础设施层 | Dify、Coze 式可视化工作流编辑器 |
| 可私有部署、可替换模型与工具的开放平台 | 绑定某一家模型或云厂商的 SaaS |
| Spring AI 等框架之上的完整运行环境 | Spring AI、LangChain4j 等开发框架的替代品 |

编排平台可以位于 OryxOS 之上，将 OryxOS 作为 Agent Runtime；OryxOS 本身专注于运行、接入和治理。

> OryxOS 的持久化数据和控制面默认位于企业基础设施内。是否有业务数据出域，取决于部署者配置的 LLM Provider、MCP Server、Webhook 和通知目标。严格的数据不出域部署需要使用域内服务并配置出站访问策略。

## 核心能力

### 统一模型接入

通过统一 Provider 抽象连接云端或本地模型：

- Agent 只引用 Provider 名称和模型，不依赖具体厂商协议
- Provider 名称到 `ChatModel` 采用显式映射
- 兼容 DeepSeek、通义、Kimi、智谱、混元、豆包及 OpenAI-compatible 服务
- 可接入 Ollama、vLLM 等企业本地推理服务
- 记录 Provider、模型、Token 用量、耗时和调用结果

### 自实现 ReAct 引擎

OryxOS 自己维护 Agent 核心循环，完整控制模型调用、Tool 调度、错误处理和审计：

```text
用户消息
  → 组装 Agent 指令、Skill 元数据、Memory 和会话历史
  → 调用 LLM Provider
  → 判断是否存在 Tool Call
      ├─ 否：返回最终响应
      └─ 是：策略检查 → Sandbox 校验 → 执行 Tool → 记录审计
                                                   ↓
                                          将结果加入下一轮
```

Spring AI 仅用于 Provider 协议转换和 Tool Schema 生成，不负责自动执行 Tool。

### 会话与长期记忆

规划中的记忆体系包括：

- Session 对话历史和跨重启恢复
- 可显式写入的长期记忆
- `CORE` 与 `ARCHIVAL` 分区
- 关键词、语义和时间等多路召回能力
- Markdown、SQLite/PostgreSQL 等可替换存储后端

会话历史只在 Prompt 中出现一次；长期记忆和 Session 由不同职责组件提供，避免上下文重复注入。

### Tool 与 MCP

所有 Tool 通过统一契约注册和执行：

- 文件、Shell、HTTP、Memory、通知等内置 Tool
- 通过 MCP Client 复用社区或企业内部 MCP Server
- 使用 Java `@Tool` Bean 深度集成 Spring 业务系统
- 所有调用统一经过 Tool Policy、Sandbox 和审计链路

推荐接入顺序：

1. 优先复用已有 MCP Server
2. 必要时使用任意语言开发 MCP Server
3. 需要低延迟或深度 Spring 集成时开发 Java Tool

### 多渠道统一接入

CLI、REST API、定时任务和企业 IM Channel 最终进入同一条 Agent 执行链路，避免不同入口产生多套业务逻辑。规划接入包括：

- CLI
- REST API
- Scheduler
- 飞书
- 企业微信
- 钉钉

### 企业治理

OryxOS 将企业治理视为 Agent OS 的长期差异化能力：

- LLM Call 与 Tool Invocation 从第一天持久化审计
- API Key、OIDC/SSO 和 RBAC
- Agent 级 Tool allow/deny 策略
- Tool Policy 与资源 Sandbox 分层治理
- 凭证加密、密钥轮换和外部 Secret 集成
- Trace、Metrics、结构化日志与 SIEM 对接
- 单机运行与多副本高可用部署

## 架构设计

![OryxOS 总体架构](docs/images/oryxos-architecture.svg)

关键架构原则：

1. **底座优先于单个 Agent**：优先建设可复用运行环境，而不是为一个场景定制后端。
2. **自实现核心，复用协议层**：ReAct Loop 自研；模型协议适配交给 Spring AI。
3. **统一执行入口**：CLI、Web、Scheduler 和 Channel 复用 `AgentService → ReActLoop`。
4. **同步阻塞模型**：核心链路保持同步，使用 Java 21 Virtual Thread 承载并发。
5. **依赖倒置**：跨模块契约位于 core，实现由下游能力模块提供，禁止循环依赖。
6. **状态外置**：运行实例尽量无状态，为 PostgreSQL 和共享 Workspace 的多副本部署预留能力。
7. **安全与审计前置**：策略、Sandbox、凭证治理和审计不是后期补丁。

## 一个目录定义一个 Agent

每个 Agent 由一个目录完整表达：

```text
.oryxos/agents/weather-assistant/
├── AGENT.md
├── skills/
├── scripts/
└── REFERENCE.md
```

`AGENT.md` 包含：

- Frontmatter：Provider、模型、可用 Tool、Channel 和运行参数
- Markdown 正文：Agent 的身份、目标和任务指令

示例：

```markdown
---
name: weather-assistant
description: 根据天气生成穿搭建议
provider:
  name: deepseek
  model: deepseek-chat
  temperature: 0.3
tools:
  - http_get
  - notify
settings:
  max_iterations: 10
  max_history_turns: 20
---

你是一名天气助理。

获取用户所在城市的天气信息，并根据温度、降雨和风力给出简洁的穿搭建议。
```

运行时从 frontmatter 派生内部 `Profile`，不维护独立的 Profile YAML 真相源。

公共 Skill 存放在 `.oryxos/skills/<name>/`。Agent 通过自身 `skills/` 中的受控相对软连接绑定 Skill：

- 软连接集合是绑定关系的唯一真相源
- Prompt 每轮只注入 Skill 名称、描述和读取路径
- `SKILL.md` 正文及附属资源由 Agent 按需读取
- Skill 是知识与流程资源，不进入 `ToolRegistry`

## Workspace 规划

```text
.oryxos/
├── agents/             # Agent definitions
├── skills/             # Shared Skills
├── memory/             # Long-term memory
├── sessions/           # Reserved session directory
├── logs/               # Structured logs
├── mcp_servers.yaml    # MCP server configuration
├── AGENTS.md           # Project-level bootstrap context
├── SOUL.md             # Default Agent identity
├── USER.md             # User preferences
└── oryxos.db           # Default SQLite database
```

文件资产便于人工审查、Git 管理和备份；Session、LLM Call、Tool Invocation 等运行数据由持久化层管理。

## 技术栈

| 领域 | 规划选型 |
| --- | --- |
| 语言与运行时 | Java 21 |
| 应用框架 | Spring Boot 3.x |
| 模型接入 | Spring AI / Spring AI Alibaba |
| HTTP | Spring MVC + Virtual Thread |
| CLI | Picocli |
| 配置与 YAML | SnakeYAML |
| 持久化 | SQLite / PostgreSQL + Spring Data JPA |
| 数据库迁移 | Flyway 双 vendor 迁移 |
| Tool 协议 | MCP |
| 日志 | SLF4J + Logback 结构化日志 |
| 部署 | Fat JAR、Docker、Kubernetes |

项目采用 Maven 多模块、Spring Boot 单体架构。模块边界围绕 core、provider、memory、tool、channel、web、storage、CLI 和 boot 等能力域演进；跨模块接口和值对象统一由 core 定义。

## 安全模型

OryxOS 的应用层安全边界包括：

- 文件路径白名单及 `toRealPath()` 真实路径校验
- Shell 可执行文件精确白名单，参数以 argv 传递，不解释 Shell 语法
- HTTP 域名与内网访问策略
- SMTP 端点白名单
- Agent 级 Tool Policy
- Skill 相对软连接和目标范围校验
- 调用超时、结果大小限制和完整审计

> [!WARNING]
> 应用层 Sandbox 用于限制 Agent 误操作，不等同于操作系统级隔离。运行不可信代码或多租户工作负载时，需要使用容器或 MicroVM Runner。将 Shell 解释器加入白名单意味着管理员明确授予了宿主机代码执行能力。

## 路线图

### 第一阶段：运行时内核

- [ ] Provider 抽象与显式模型映射
- [ ] 自实现 ReAct Loop
- [ ] CLI Channel
- [ ] Session 与长期记忆
- [ ] 内置 Tool、MCP Client 和 Sandbox
- [ ] SQLite 持久化与基础审计
- [ ] REST API
- [ ] 多 Agent 共存和验收 Demo

### 第二阶段：企业能力

- [ ] 飞书、企业微信和钉钉 Channel
- [ ] Scheduler 与通知系统
- [ ] Provider fallback 与可靠性治理
- [ ] Knowledge、Persona 和增强 Memory
- [ ] API Key、OIDC/SSO、RBAC 和 Tool Policy
- [ ] PostgreSQL、多副本协调和共享 Workspace
- [ ] Docker、Helm、Metrics 与 OpenTelemetry

### 第三阶段：生态建设

- [ ] Skill 与 Tool Marketplace
- [ ] A2A 协作和跨节点 Agent 发现
- [ ] Kubernetes Operator
- [ ] 多语言 SDK
- [ ] 可视化管理和开发工具

路线图会随真实使用反馈调整。当前 Feature 的 Spec、Plan 和验收测试优先于历史阶段描述。

## 快速开始

仓库当前仅包含设计文档，尚无可构建或可运行的应用。现阶段可以从以下文档开始了解并参与项目：

1. 阅读[行业研究](docs/IndustryResearch.md)，了解产品机会与定位。
2. 阅读[需求分析](docs/DemandAnalysis.md)，了解功能边界和验收目标。
3. 阅读[技术方案](docs/TechnicalSolution.md)，了解架构和关键设计决策。
4. 阅读[AI 编程指南](docs/AiProgrammingGuide.md)，了解项目的 Spec-driven 开发流程。

首个可运行版本提交后，本节将补充 JDK、Maven、配置、构建、启动和部署命令。

## 设计文档

| 文档 | 回答的问题 |
| --- | --- |
| [行业研究](docs/IndustryResearch.md) | 为什么需要 OryxOS，行业和 Java 生态中存在哪些机会 |
| [需求分析](docs/DemandAnalysis.md) | OryxOS 要解决什么问题、提供哪些能力、如何验收 |
| [技术方案](docs/TechnicalSolution.md) | 系统如何分层、模块如何协作、关键能力如何实现 |
| [AI 编程指南](docs/AiProgrammingGuide.md) | 如何通过 Constitution、Spec、Plan 和 Tasks 实施项目 |

四份文档并非同一时间点的快照。出现历史口径差异时，实施优先级为：当前 Feature Spec 和验收测试 → 项目 Constitution → 最新技术方案 → 需求分析 → 行业研究 → AI 编程指南中的历史示例。

## 参与贡献

OryxOS 仍处于早期阶段，当前特别欢迎以下贡献：

- 发现并说明需求与技术方案之间的不一致
- 为关键架构和安全决策补充可验证的依据
- 改进验收标准、API 契约和数据模型
- 完善文档、示例和术语表达
- 讨论最小可运行版本的实现范围

提交较大改动前，建议先创建 Issue 说明问题、目标、范围和设计取舍，避免实现与当前项目阶段不一致。代码贡献规范、行为准则和安全报告流程将在进入实现阶段前补充。

## 项目愿景

OryxOS 的长期目标是形成一个开放、中立、由社区共同治理的企业 Agent 基础设施项目，并以进入 Apache 软件基金会、成长为 Apache 顶级项目作为长期愿景。

OryxOS 当前不是 Apache 软件基金会项目，也未获得 Apache 软件基金会背书。

## 开源许可证

项目尚未确定开源许可证。在根目录添加正式 `LICENSE` 文件之前，请勿假定仓库内容已获得某种开源授权。
