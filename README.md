<p align="center">
  <img src="docs/images/oryxos-logo.svg" alt="OryxOS Logo" width="240">
</p>

<h1 align="center">OryxOS</h1>

<p align="center"><strong>企业完全掌控的 Java 原生 Agent OS</strong></p>

OryxOS 是一个面向企业私有部署场景的 AI Agent 统一运行底座。它负责管理多个 Agent 共享的模型接入、ReAct 循环、会话与记忆、工具调用、定时任务、REST API、安全边界和审计数据，让业务团队专注于配置 Agent 和开发业务 Tool，而不必为每个场景重复搭建 Agent 后端。

> [!IMPORTANT]
> OryxOS 当前处于 **Pre-Alpha / 工程骨架阶段**。九模块 Maven 工程已经建立并可完成编译打包，但 Provider、ReAct、Memory、Tool 和 Web Service 等业务能力尚未实现。本文所述能力主要是项目目标，不代表当前已经完成。

## 目录

- [为什么做 OryxOS](#为什么做-oryxos)
- [项目定位](#项目定位)
- [核心能力](#核心能力)
- [总体架构](#总体架构)
- [定义一个 Agent](#定义一个-agent)
- [Workspace 规划](#workspace-规划)
- [技术栈](#技术栈)
- [运行方式规划](#运行方式规划)
- [安全模型](#安全模型)
- [项目阶段](#项目阶段)
- [快速开始](#快速开始)
- [网站开发](#网站开发)
- [文档](#文档)
- [典型应用场景](#典型应用场景)
- [贡献](#贡献)
- [开源许可证](#开源许可证)

## 为什么做 OryxOS

企业 Agent 从 Demo 走向生产环境时，困难通常不再是“能否调用模型”，而是：

- 如何在企业自己的基础设施中私有部署
- 如何统一管理多个 Agent，而不是形成多个独立后端
- 如何接入企业现有 ERP、CRM、CMDB、监控和知识系统
- 如何约束文件、Shell、HTTP 和外部 Tool 的权限
- 如何持续保存 Session、Memory、Tool Invocation 和 LLM Call
- 如何纳入企业现有 Java 运维、安全、审计与合规体系

Java/Spring 生态已经具备成熟的 Web、微服务、配置、监控和运维基础设施，也有 Spring AI 等模型接入框架，但仍缺少一个开箱即用的 Agent OS 运行底座。OryxOS 希望补齐这一层。

## 项目定位

OryxOS 专注于 **Agent Runtime / Agent OS 底座层**：

- OryxOS 的产物是配置出来并长期运行的 Agent
- Spring AI 等框架为 OryxOS 提供底层模型连接能力
- Dify、Coze 等工作流平台可以把 OryxOS 作为后端运行时
- OryxOS 不提供可视化工作流编排，也不把显式多 Agent 流程图作为核心能力

一句话概括：

> 框架提供开发 Agent 的材料，编排平台定义业务流程，OryxOS 提供让多个 Agent 持续运行、统一接入和接受治理的底座。

## 核心能力

### Provider：统一模型接入

通过统一 Provider 抽象连接云端或本地大模型。Agent 只引用 Provider 名称，不依赖具体厂商协议。

- 基于 Spring AI / Spring AI Alibaba 对接模型
- 支持显式的 Provider 名称到 `ChatModel` 映射
- 记录模型、Provider、Token 用量和调用耗时
- 计划支持 DeepSeek、通义、Kimi、智谱、混元、豆包及 OpenAI-compatible 服务
- 可接入 Ollama、vLLM 等企业本地推理服务

### ReAct：Agent 运行引擎

OryxOS 自己维护 ReAct 循环，完整控制消息、模型调用和 Tool 执行：

```text
用户消息
  → 组装 Prompt
  → 调用 Provider
  → 判断是否需要 Tool
      ├─ 否：返回最终响应
      └─ 是：校验并执行 Tool
             → 追加 Tool Result
             → 继续下一轮
```

Spring AI 只负责模型连接、协议转换和 Tool Schema 生成，**不负责自动执行 Tool**，避免同一个 Tool 被重复调用。

### Memory：会话与长期记忆

核心阶段计划实现：

- Session 对话历史
- SQLite 持久化和跨重启恢复
- 基于 `MEMORY.md` 的极简长期记忆
- `save_memory` 和 `recall_memory` 内置 Tool
- 对话历史截断和最大上下文控制

语义检索、向量数据库、情景记忆和 Memory Wiki 属于后续增强能力。

### Tool：统一工具体系

Agent 可以通过 Function Calling 调用实际能力：

- 内置文件、进程、HTTP、Memory 和通知 Tool
- 通过 MCP Client 复用外部 MCP Server
- 通过 Java `@Tool` Bean 深度集成企业系统
- 所有 Tool 统一注册到 `ToolRegistry`
- 所有调用统一经过 `ToolExecutor`、Sandbox 校验和审计记录

业务能力的推荐接入顺序：

1. 优先复用现有 MCP Server
2. 必要时使用任意语言开发 MCP Server
3. 对性能或 Spring 深度集成有要求时开发 Java Tool

### Web Service：企业系统集成入口

通过 REST API 向业务系统暴露 Session、Agent、Profile、Memory、Tool 和系统状态。CLI、REST API 和 Scheduler 最终进入同一条 `AgentService` 处理链路，避免出现多套运行逻辑。

## 总体架构

![OryxOS 总体架构](docs/images/oryxos-architecture.svg)

分层职责：

| 层次 | 职责 |
| --- | --- |
| 接入层 | CLI、REST API、Scheduler 以及未来 Channel |
| 引擎层 | `AgentService`、`ReActLoop`、`PromptBuilder`、`ToolExecutor` |
| 能力层 | Provider、Memory、Tool、Sandbox |
| 基础层 | Agent/Profile 加载、Workspace、SQLite、配置、日志与审计 |

## 定义一个 Agent

OryxOS 使用“一个目录定义一个 Agent”的模型：

```text
.oryxos/agents/weather-assistant/
├── AGENT.md
├── skills/
├── scripts/
└── REFERENCE.md
```

`AGENT.md` 包含两部分：

- Frontmatter：Provider、模型、可用 Tool、Channel、调度和运行参数
- Markdown 正文：Agent 的身份、目标和任务指令

示例：

```yaml
---
name: weather-assistant
description: Generate weather and outfit suggestions

identity:
  agent_name: Weather Assistant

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
```

```markdown
你是一名天气助理。

获取用户所在城市的天气信息，并根据温度、降雨和风力给出简洁的穿搭建议。
```

运行时由 `AgentLoader.deriveProfile()` 将 frontmatter 派生成 `Profile`，正文作为 Agent 指令进入系统提示词。

公共 Skill 存放在 `.oryxos/skills/<name>/`，Agent 通过自身 `skills/` 目录中的受控相对软链接绑定 Skill。运行时只预加载 Skill 元数据，正文和附属资源按需读取。

> Agent 目录和 Skill 都不是 Tool，不会被注册到 `ToolRegistry`。

## Workspace 规划

```text
.oryxos/
├── agents/             # Agent definitions
├── skills/             # Shared Skills
├── output/             # Agent outputs
├── memory/
│   └── MEMORY.md       # Long-term memory
├── sessions/           # Session data
├── logs/               # Structured logs
├── mcp_servers.yaml    # MCP server configuration
├── AGENTS.md           # Project-level bootstrap context
├── SOUL.md             # Default Agent identity
├── USER.md             # User preferences
└── oryxos.db           # SQLite database
```

Agent 定义、Bootstrap、Skill 和 Markdown Memory 保存在文件系统中，便于人工编辑、Git 管理和备份。Session、Tool Invocation、LLM Call 和调度执行记录等运行时数据存入 SQLite。

## 技术栈

| 领域 | 计划选型 |
| --- | --- |
| 语言与运行时 | JDK 21 |
| 应用框架 | Spring Boot 3.x |
| 模型接入 | Spring AI / Spring AI Alibaba |
| HTTP | Spring MVC + Virtual Thread |
| CLI | Picocli |
| 持久化 | SQLite + Spring Data JPA |
| 数据库迁移 | Flyway |
| MCP | MCP Java SDK |
| 日志 | SLF4J + Logback |
| 可观测性 | Micrometer + Prometheus（扩展阶段） |

OryxOS 采用九模块 Maven Reactor 和 Spring Boot 单体架构，最终由 `oryxos-boot` 聚合依赖并生成一个可执行 JAR。

| 模块 | 职责 |
| --- | --- |
| `oryxos-core` | 核心契约与运行时编排 |
| `oryxos-provider` | LLM Provider 抽象与模型映射 |
| `oryxos-memory` | Session 与长期记忆能力 |
| `oryxos-tool` | 内置 Tool、MCP、Registry 与 Sandbox |
| `oryxos-channel-cli` | 本地交互 Channel |
| `oryxos-web` | REST API 与 Web 接入层 |
| `oryxos-storage` | SQLite 持久化与 Repository |
| `oryxos-cli` | Picocli 命令行入口和独立可执行 CLI JAR |
| `oryxos-boot` | Spring Boot 启动与可执行 JAR 聚合 |

## 运行方式规划

| 模式 | 计划命令 | 用途 |
| --- | --- | --- |
| 交互模式 | `oryxos chat` | 本地调试和多轮对话 |
| API 模式 | `oryxos serve` | 提供 REST API 和定时任务 |
| Gateway 模式 | `oryxos gateway` | 常驻运行多个 Channel |

这些命令尚未实现，目前不能执行。

## 安全模型

安全能力按阶段演进。

核心阶段：

- 文件真实路径和目录白名单检查
- 可执行文件与参数数组校验
- HTTP 域名和网络策略检查
- Tool 超时与结果限制
- 密钥通过环境变量或独立 Secret 来源注入
- `tool_invocations` 和 `llm_calls` 从第一天开始持久化

扩展阶段：

- 容器或 MicroVM 级 Tool 隔离
- API Key、OIDC/SSO 和 RBAC
- 多租户和 Tool Policy
- KMS/Vault 与密钥轮换
- 完整审计查询、脱敏、防篡改和 SIEM 导出

> 核心阶段的 `WhitelistSandbox` 是应用层防护，不是进程隔离。项目达到对应安全能力前，不应运行不可信或多租户代码，也不应直接用于高敏感生产场景。

## 项目阶段

当前阶段：**Pre-Alpha / Maven 工程骨架**。

- [x] 行业研究与产品定位
- [x] 需求分析
- [x] 技术方案
- [x] AI 辅助研发指南
- [x] 创建九模块 Maven 工程并通过完整打包
- [ ] 冻结其余 1.0 需求和架构基线
- [ ] Provider 与 ReAct 最小纵向链路
- [ ] Memory 与 Tool 体系
- [ ] SQLite 持久化和审计
- [ ] REST API 与 Scheduler
- [ ] 验收 Demo 和工程化发布

计划中的主体开发顺序：

```text
Provider → ReAct → (Memory ∥ Tool) → Web Service
```

## 快速开始

### 环境要求

- JDK 21 或更高版本
- Maven 3.9 或更高版本

### 编译和打包

```bash
mvn clean package
```

构建成功后，可执行 Spring Boot JAR 位于：

```text
oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar
```

启动应用：

```bash
java -jar oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar
```

应用会启动内嵌 Tomcat 并监听 `8080` 端口。当前尚未实现业务 Controller，因此访问根路径会返回 `404 Not Found`，这是现阶段的预期行为。

SQLite 尚未接入，`oryxos-boot/src/main/resources/application.yaml` 暂时排除了 DataSource/JPA 自动配置。后续补充数据库驱动和连接配置时，应同时删除这些临时排除项。当前 Boot JAR 只用于验证九模块聚合和 Spring Boot 启动，不应作为可用的 OryxOS 服务部署。

### 查看 CLI 版本

`oryxos-cli` 会额外生成包含依赖的独立可执行 JAR。无参数运行和 `--version` 都会输出当前版本：

```bash
java -jar oryxos-cli/target/oryxos-cli-0.1.0-SNAPSHOT-jar-with-dependencies.jar
java -jar oryxos-cli/target/oryxos-cli-0.1.0-SNAPSHOT-jar-with-dependencies.jar --version
```

输出：

```text
OryxOS 0.1.0-SNAPSHOT
```

其他 CLI 子命令尚未实现。

常用开发命令：

```bash
# Run all tests
mvn test

# Test one module and its dependencies
mvn -pl <module> -am test

# Run one test class
mvn -pl <module> -Dtest=<TestClass> test
```

随着功能实现，本节将继续补充 Provider 配置、`oryxos init`、CLI、REST API 和 Docker/Kubernetes 部署说明。

## 网站开发

项目主页位于 [website/](website/)，使用 VitePress 1.6.4 和 Vue 构建，英文页面位于 `/`，中文页面位于 `/zh/`。网站与 Maven Reactor 相互独立，不进入默认 Java 构建生命周期。

```bash
# Install locked dependencies
npm --prefix website ci

# Start the development server
npm --prefix website run dev

# Build the static website
npm --prefix website run build

# Preview the production build
npm --prefix website run preview
```

静态产物输出到 `website/.vitepress/dist/`。当前 GitHub Pages 地址为 [gxstax.github.io/oryxos](https://gxstax.github.io/oryxos/)，默认使用 `base: '/oryxos/'`。自定义域名 [oryxos.gxstax.com](https://oryxos.gxstax.com) 的 DNS 生效后，可通过 `ORYXOS_SITE_BASE=/` 和 `ORYXOS_SITE_URL=https://oryxos.gxstax.com` 切换到根域名构建。

## 文档

| 文档 | 内容 |
| --- | --- |
| [行业研究](docs/IndustryResearch.md) | Agent OS 行业格局、Java 生态机会和产品定位 |
| [需求分析](docs/DemandAnalysis.md) | 产品范围、功能需求、非功能需求和验收标准 |
| [技术方案](docs/TechnicalSolution.md) | 架构、技术决策、模块、数据与核心流程 |
| [AI 编程指南](docs/AiProgrammingGuide.md) | Spec-Kit 主体开发和后续增量开发流程 |
| [Claude Code 指南](CLAUDE.md) | Claude Code 在本仓库中的长期工作约束 |

需求定义“做什么”，技术方案定义“怎么做”，行业研究提供定位依据，AI 编程指南只定义研发协作方式。

## 典型应用场景

- **运维助手**：读取告警和日志，调用诊断或恢复 Tool，记录处理过程并发送通知
- **知识管理助手**：检索企业内部文档和历史案例，生成带引用的建议草稿
- **销售助手**：连接 CRM、工商信息和知识库，为客户拜访生成简报
- **研发助手**：连接 GitHub、CI、Jira 和内部文档，辅助代码与交付流程
- **自动日报**：由 Scheduler 定时触发，调用外部数据 Tool，生成结果并通过 `notify` 推送

## 贡献

项目当前已经完成九模块工程骨架，正在进入核心能力实现阶段。当前适合贡献的内容包括：

- 发现并说明需求或技术方案中的不一致
- 为关键决策补充 ADR
- 改进 API、数据模型和安全边界设计
- 补充可验证的验收标准
- 修正文档错误和提升可读性

代码贡献流程和 `CONTRIBUTING.md` 将在首个核心能力实现前补充。提交实现前，请先确认对应需求属于当前发布范围，不要把扩展阶段功能提前加入核心阶段。

## 开源许可证

项目尚未确定开源许可证。正式对外发布前将补充 `LICENSE` 文件；在许可证明确之前，请勿假定仓库内容已经获得某种开源授权。
