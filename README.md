<p align="center">
  <img src="docs/images/logo.svg" alt="OryxOS Logo" width="280">
</p>

<div align="center">

# OryxOS

**企业 Agent 操作系统（Agent Harness OS）**

你用一句自然语言发布一个任务 → 底座把它拆解 → 组织一支 Agent 团队 → 多个 Agent 分工协作 → 交付一个结果。**让每一家公司，都能用自然语言跑起来自己的 Agent。**

[定位](#定位) · [为什么需要 OryxOS](#为什么需要-oryxos) · [核心能力](#核心能力) · [架构设计](#架构设计) · [路线图](#路线图) · [快速开始](#快速开始)

</div>

> [!IMPORTANT]
> OryxOS 当前处于 **Pre-Alpha / 工程地基阶段**。仓库已经具备一个可构建、可启动的 9 模块 Maven 工程骨架（Java 21 + Spring Boot 3），但 Provider、ReAct、Memory、Tool 等核心运行时能力仍在实现中，尚不是可用或可投入生产的 Agent OS 发行版。下文描述的是项目目标与规划能力，不代表全部已经实现。

## 定位

OryxOS 是面向企业私有部署的 **Agent Harness OS**。agent harness（运行骨架）是套在模型外面、把模型变成能干活的 Agent 的那层脚手架：驱动 reason → act → observe 循环、它可调用的工具与执行机制、每次调用前组装好的上下文、它积累的记忆、约束它的沙箱、记录它做过什么的审计。裸模型只会生成文本，harness 才让它可靠、安全地「做事」。

**北极星公式：**

```
自然语言(md) + Memory + Tool + MCP + Skill + 知识库 + Notify = 一个 Agent
```

> 一个目录定义一个 Agent，一个底座运行一群 Agent，私有部署，数据不出域。原生对接 MCP 与 A2A 开放协议，覆盖模型接入、推理循环、记忆、工具调用、对外服务五大核心能力——让一群 Agent 像一群进程跑在操作系统上一样，可靠地运行和协同。

## 为什么需要 OryxOS

每家公司都有该交给 Agent 的活，但 Agent 大多还停在 demo，卡在四道门槛上：

| 门槛 | 症状 | OryxOS 的解法 |
| --- | --- | --- |
| 定义 Agent 要写代码 | 最懂业务的人反而做不了 | 自然语言定义 |
| 数据要被平台拿走 | 合规过不去 | 私有部署 |
| 执行是黑盒 | 没审计、没白名单、没人审批，不敢上生产 | 全链路审计 + 沙箱 |
| 跑一个容易、跑一群难 | 没人把「一群 Agent 的操作系统」这一层交给你 | 一队 Agent 的生命周期与治理 |

更深一层的判断是：**让 Agent 在生产环境可靠工作，瓶颈通常不在模型本身，而在 Agent 的运行环境。** OryxOS 做的不是又一个 Agent，而是让一群 Agent 可靠运行和协同的底座本身。

### Agent runtime 与 Agent Harness OS

Agent runtime 是让单个 Agent 跑起来的执行内核（调模型、执行工具、管上下文、控推理循环）。**Agent Harness OS** 在 runtime 之上，管理的是一群 Agent：生命周期、统一的对外渠道与对内接入、统一的记忆、多租户与治理，以及分布式形态下的跨节点协作。

> 一句话：runtime 让一个 Agent 跑起来，Agent Harness OS 让一群 Agent 被运行和管理起来。**OryxOS 是后者。**

## 五大核心能力

### 对接 LLM

通过 Provider 抽象统一对接主流大模型，Agent 不感知具体厂商，运行时切换无锁定，支持本地推理；多 Provider 并存通过显式映射区分。

### ReAct 循环

Agent 的推理引擎，自己实现不套外部框架：LLM 思考是否调工具、调哪个，OryxOS 执行后回填结果，LLM 再决定下一步，直到给出最终响应或达到最大迭代次数。循环行为完全可控。Spring AI 仅用于协议转换与 Tool Schema 生成。

### 记忆

让 Agent 跨对话保留状态。会话记忆加长期记忆两层；长期记忆用文件形态、关键词检索，接口预留向量检索升级空间。

### 工具体系

Agent 通过工具操作外部世界。内置文件、Shell、HTTP 等基础工具；扩展三档接入，门槛从低到高：零代码写 Agent 目录加复用现成 MCP server、轻代码自写 MCP server、重代码用原生方法。

### 对外服务

所有能力通过 REST API 对外暴露，业务系统 HTTP 接入，任何开发语言都可集成。

## 核心特性

- 🤖 **一个目录 = 一个 Agent**：一个包含 `AGENT.md` 的目录定义一个 Agent，不用写代码，多个 Agent 同实例并存
- ☕ **Java 原生**：基于 Java 与 JDK 21，单可执行 JAR 单二进制部署，复用现有 Java 运维工具链
- 🔒 **私有可控**：装在企业自己的 K8s、虚拟机或物理机上，数据不出域，不锁任何云
- 🛡️ **安全隔离**：工具调用经文件、命令、网络白名单校验，强制沙箱隔离，凭证走企业密钥体系不落地，全链路可审计，从第一天就把安全做进架构
- 🧠 **自实现 ReAct**：核心推理循环自己实现，不套外部 Agent 框架，机制完全可控
- 🔌 **对接开放标准**：工具用 MCP、Agent 协作用 A2A、Agent 目录借 Anthropic Agent Skills 的形态，与生态协同不另立协议
- 🧩 **三档工具扩展**：从零代码 Agent 目录到自写 MCP server 到原生方法，按门槛自由选择
- 💾 **跨对话记忆**：会话加长期两层记忆，让 Agent 记得住上下文
- 🌐 **无状态可扩展**：运行实例无状态、状态外置，从架构起为走向分布式留好路

## 架构设计

![OryxOS 总体架构](docs/images/oryxos-architecture.svg)

关键架构原则：

1. **底座优先于 Agent**：最重要的交付不是某个强大的 Agent，而是让任意 Agent 可靠运行的环境。
2. **自实现核心，可控优先**：核心推理循环自己实现；底层模型协议适配复用成熟库，不重复造轮子。
3. **配置即 Agent**：一个 Agent 由一份配置定义，而不是由代码写出。
4. **统一执行入口**：CLI、Web、Scheduler 和 Channel 复用 `AgentService → ReActLoop`。
5. **无状态实例，状态外置**：从单机平滑走向分布式的前提。
6. **安全是地基不是补丁**：工具来源受控、最小权限、强制沙箱、凭证不落地、全链路可审计，安全从第一天就在架构里。
7. **分阶段克制**：当前只做运行时内核的最小完备集，治理与重型分布式基础设施留到后续，每次架构升级都用真实使用数据证明其必要性。

## 一个目录定义一个 Agent

每个 Agent 由一个目录完整表达：

```text
.oryxos/agents/weather-assistant/
├── AGENT.md        # frontmatter（运行配置）+ 正文（任务指令）
├── skills/         # 指向公共 Skill 实体的相对软连接
├── scripts/
└── REFERENCE.md
```

`AGENT.md` = frontmatter（Provider、模型、可用 Tool、Channel、运行参数）+ Markdown 正文（Agent 的身份、目标与任务指令）：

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

公共 Skill 存放在 `.oryxos/skills/<name>/`，Agent 通过自身 `skills/` 中的**受控相对软连接**绑定：

- 软连接集合是绑定关系的唯一真相源
- Prompt 每轮只注入 Skill 名称、描述与读取路径（渐进式披露）
- `SKILL.md` 正文及附属资源由 Agent 按需读取
- Skill 是知识与流程资源，不进入 `ToolRegistry`

## Workspace 结构

```text
.oryxos/
├── agents/             # 每个子目录 = 一个 Agent
├── skills/             # 公共 Skill 实体库
├── memory/             # 长期记忆
├── sessions/           # 会话数据（备用目录）
├── logs/               # 结构化日志
├── mcp_servers.yaml    # MCP server 配置
├── AGENTS.md           # 项目级 agent 行为说明
├── SOUL.md             # 默认 agent 人格定义
├── USER.md             # 用户偏好（只读）
└── oryxos.db           # 默认 SQLite 数据库
```

文件资产便于人工审查、Git 管理与备份；Session、LLM Call、Tool Invocation 等运行数据由持久化层管理。

## 技术栈

| 领域 | 选型 |
| --- | --- |
| 语言与运行时 | Java 21 |
| 应用框架 | Spring Boot 3.x |
| 模型接入 | Spring AI / Spring AI Alibaba（仅协议转换 + Schema 生成） |
| HTTP | Spring MVC + Virtual Thread |
| CLI | Picocli |
| 配置与 YAML | SnakeYAML |
| 持久化 | SQLite / PostgreSQL + Spring Data JPA |
| 数据库迁移 | Flyway 双 vendor 迁移 |
| Tool 协议 | MCP |
| 日志 | SLF4J + Logback 结构化日志 |
| 部署 | Fat JAR、Docker、Kubernetes |

项目采用 Maven 多模块、Spring Boot 单体架构。模块边界围绕 core、provider、memory、tool、channel、web、storage、cli、boot 等能力域演进；跨模块接口与值对象统一由 core 定义。

## 安全模型

OryxOS 的应用层安全边界包括：

- 文件路径白名单及 `toRealPath()` 真实路径校验
- Shell 可执行文件精确白名单，参数以 argv 直传，不解释 Shell 语法
- HTTP 域名与内网访问策略
- SMTP 端点白名单
- Agent 级 Tool Policy
- Skill 相对软连接与目标范围校验
- 调用超时、结果大小限制与完整审计

> [!WARNING]
> 应用层 Sandbox 用于限制 Agent 误操作，**不等同于操作系统级隔离**。运行不可信代码或多租户工作负载时，需要使用容器或 MicroVM Runner；将 Shell 解释器加入白名单意味着管理员明确授予了宿主机代码执行能力。

## 路线图

开发理念是：**慢就是快，克制且聚焦。** 先把单机的运行时内核做扎实，让一个节点上运行和管理一群 Agent 这件事真正可用、有人用，再在它之上逐步生长出分布式能力。分布式是终态愿景，但工程上坚持单机先行，不一开始就堆一个无法落地的大型架构。

- **阶段一（当前）单机运行时内核**：五大核心能力跑通——配置即 Agent、多 Agent 并存、REST API 接入、对接 MCP；把单节点运行和管理一群 Agent 做到可用。
- **阶段二（规划）底座分布式**：节点无状态化、状态外置、多副本部署，支撑更大规模与高可用。
- **阶段三（愿景）跨节点 Agent 协作**：引入 Agent 通信底座、对接 A2A，让多节点上的 Agent 跨节点发现、委托、可靠异步协同。
- **横向能力（伴随各阶段逐步补齐）**：多租户、SSO、完整审计、工具策略、可观测、Web 管理。

路线图会随真实使用反馈调整；当前 Feature 的 Spec、Plan 与验收测试优先于历史阶段描述。

## 快速开始

> 当前仓库已经具备可构建、可启动、可监控的工程地基，并提供 `/api/v1/health`、`/api/v1/info` 和 OpenAPI；Provider、ReAct、Memory、Tool 等 Agent 运行时能力仍在实现中。

**环境要求**：JDK 21，Maven 3.9+。

```bash
# 运行测试、Google Java Format、Checkstyle 和 SpotBugs
mvn clean verify

# 构建全部模块
mvn clean package

# 启动 Spring Boot 应用（Tomcat 默认端口 8080）
java -jar oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar

# 检查工程地基端点
curl http://localhost:8080/api/v1/health
curl http://localhost:8080/api/v1/info
curl http://localhost:8080/actuator/health

# 打印 CLI 版本
java -jar oryxos-cli/target/oryxos-cli-0.1.0-SNAPSHOT-executable.jar --version

# 构建后执行完整启动冒烟测试
scripts/smoke-test.sh

# 深度依赖漏洞扫描（首次下载漏洞数据可能较慢）
mvn -Psecurity verify
```

OpenAPI JSON 位于 `/v3/api-docs`，Swagger UI 位于 `/swagger-ui.html`。

> 数据库自动配置在 SQLite 持久化实现前暂时关闭；当前发行物仍不是生产可用的 Agent OS。

## 设计文档

| 文档 | 回答的问题 |
| --- | --- |
| [项目定位](docs/oryxos.md) | OryxOS 是什么、北极星公式与愿景 |
| [行业研究](docs/IndustryResearch.md) | 为什么需要 OryxOS，行业与 Java 生态中存在哪些机会 |
| [需求分析](docs/DemandAnalysis.md) | OryxOS 要解决什么问题、提供哪些能力、如何验收 |
| [技术方案](docs/TechnicalSolution.md) | 系统如何分层、模块如何协作、关键能力如何实现 |
| [AI 编程指南](docs/AiProgrammingGuide.md) | 如何通过 Constitution、Spec、Plan、Tasks 实施项目 |

多份文档并非同一时间点的快照。出现历史口径差异时，实施优先级为：当前 Feature Spec 与验收测试 → 项目 Constitution → 最新技术方案 → 需求分析 → 行业研究 → AI 编程指南中的历史示例。

## 参与贡献

OryxOS 仍处于早期阶段，当前特别欢迎以下贡献：

- 发现并说明需求与技术方案之间的不一致
- 为关键架构与安全决策补充可验证的依据
- 改进验收标准、API 契约与数据模型
- 完善文档、示例与术语表达
- 讨论最小可运行版本的实现范围

提交较大改动前，建议先创建 Issue 说明问题、目标、范围与设计取舍，避免实现与当前项目阶段不一致。

## 项目信息

- **语言**：Java（JDK 21）
- **协议**：Apache License 2.0
- **生态**：gxstax/oryxos
- **长期目标**：走进 Apache 基金会，努力成为 Apache 顶级项目

> OryxOS 当前不是 Apache 软件基金会项目，也未获得 Apache 软件基金会背书。
