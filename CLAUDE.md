# CLAUDE.md

本文件为 Claude Code（claude.ai/code）在本仓库中工作时提供指导。

## 仓库状态

本仓库已经建立九模块 Maven Reactor，使用 JDK 21、Spring Boot 3.4.1 和 `io.oryxos` Group ID。`mvn clean package` 已验证可以完成全部模块编译，并在 `oryxos-boot/target/` 生成 Spring Boot 可执行 JAR。

当前业务能力尚未实现。`oryxos-cli` 已有 Main 入口和两个版本输出测试，其余模块仍只有工程骨架和包说明；项目尚未添加 Maven Wrapper。不得把“可以打包和启动”描述为“业务功能已经可用”。新增代码时保持 Java 21 兼容，并从已经确认的规格中确定功能范围。

`oryxos-boot/src/main/resources/application.yaml` 当前临时排除了 DataSource、Hibernate JPA 和 JPA Repository 自动配置，使数据库实现完成前的 Fat JAR 可以启动。后续接入 SQLite 驱动、连接配置和 Repository 时，必须删除这些排除项并重新验证启动。

## 权威文档

修改产品范围或架构前，先阅读对应文档：

1. `docs/DemandAnalysis.md`：产品范围和验收需求，是“做什么”的权威依据。
2. `docs/TechnicalSolution.md`：架构和实现决策；与已确认的需求范围对齐后，作为“怎么做”的权威依据。
3. `docs/IndustryResearch.md`：产品定位、行业背景和长期方向，不是实现任务清单。
4. `docs/AiProgrammingGuide.md`：研发流程指南；它消费需求和技术方案，不得反过来重新定义项目范围。

当前工程已经确定采用 9 个核心模块；Persona、Knowledge 和企业 IM Channel 等独立模块不属于当前 Reactor。其他文档仍存在版本漂移。工作依赖以下事项时，不得直接在代码或文档中隐式解决，必须请求决策，或通过明确的 ADR/规格记录决议：

- 发布验收 Demo 是 2 个、3 个还是 5 个
- CLI 命令是 12 个还是 13 个
- Memory 使用极简 `MEMORY.md`，还是多后端加混合/向量检索
- 核心阶段只支持 CLI，还是包含飞书、企微和钉钉模块
- 配置修改需要重启，还是支持运行时注册和文件监听
- 核心 Tool 的准确清单

## Maven 模块边界

当前九个模块及稳定职责如下：

- `oryxos-core`：核心契约和运行时编排；其他模块可以依赖它，它不得反向依赖接入或基础设施实现。
- `oryxos-provider`：Provider 抽象与显式模型映射，依赖 `oryxos-core`。
- `oryxos-memory`：Session/长期记忆能力，依赖 `oryxos-core`。
- `oryxos-tool`：内置 Tool、MCP、Registry 和 Sandbox，依赖 `oryxos-core`。
- `oryxos-channel-cli`：本地交互 Channel，依赖 `oryxos-core`。
- `oryxos-storage`：持久化适配器和 Repository，依赖 `oryxos-core`。
- `oryxos-web`：REST 接入层，可组合 Provider、Memory、Tool 和 Storage，不承载核心业务规则。
- `oryxos-cli`：Picocli 命令入口，组合 Core 和 CLI Channel。
- `oryxos-boot`：只负责 Spring Boot 启动、依赖聚合和可执行 JAR 打包。

跨模块依赖版本统一由根 `pom.xml` 的 `dependencyManagement` 管理。不要在子模块中重复声明内部模块版本，也不要把业务实现放入 `oryxos-boot`。

## Website 架构

项目主页位于 `website/`，是独立于 Maven Reactor 的 VitePress 1.6.4 静态站点。不要把它移动到 `oryxos-web/src/main/resources`，也不要让默认 Maven 生命周期安装 Node 依赖。

- 英文根路由为 `/`，中文路由为 `/zh/`。
- 首页结构在 `website/.vitepress/theme/components/Home.vue`，双语文案集中在 `home-content.ts`，不得在组件中维护两套分散文案。
- 全局视觉和响应式规则在 `custom.css`；保持浅色、黑白灰主体和少量 OryxOS 青色强调。
- 对外文档位于 `website/docs/` 与 `website/zh/docs/`；根目录 `docs/` 仍是内部权威需求与技术方案，不要整目录直接公开或复制成第二份事实来源。
- `website/public/` 只放网站静态资产。正式仓库为 `https://github.com/gxstax/oryxos`。当前 GitHub Project Pages 使用 `https://gxstax.github.io/oryxos/` 和 `base: '/oryxos/'`；自定义域名 `https://oryxos.gxstax.com` 的 DNS 生效后，通过 `ORYXOS_SITE_BASE=/` 与 `ORYXOS_SITE_URL=https://oryxos.gxstax.com` 切换为根域名构建。
- 网站使用 npm lockfile；依赖安装使用 `npm ci`，构建产物为 `website/.vitepress/dist/`。

## 产品边界

OryxOS 是面向企业私有部署场景的 Java 原生 Agent OS 运行时。多个业务 Agent 共享 Provider、ReAct、Memory、Tool、Sandbox、Session、调度、API 和审计基础设施。业务团队通过定义 Agent 和 Tool 来构建业务能力，而不是为每个场景重复开发一套 Agent 后端。

OryxOS 专注运行时层，不实现可视化工作流编排、显式多 Agent 工作流图或通用任务编排。工作流产品可以通过 API 调用 OryxOS；Java AI 框架是 OryxOS 底层使用的实现依赖。

必须区分不同交付阶段：

- **核心阶段**：单节点运行时内核和最短端到端链路。
- **扩展阶段**：认证、SSO、RBAC、多租户、完整 Tool Policy、容器隔离、完整审计查询、企业 IM Channel、可观测性看板、Provider 故障转移和高可用。
- 不得把核心阶段的白名单 Sandbox 或无认证 API 描述为生产级隔离或完整企业治理能力。

## 不可随意变更的技术决策

除非已经批准的规格或 ADR 明确修改，否则必须保持以下决策：

- 使用 JDK 21 和 Spring Boot 3.x。
- 使用 Maven 多模块工程，最终打包为一个 Spring Boot 可执行 JAR。
- 使用 Spring MVC 和 Java 21 Virtual Thread 编写同步代码；核心链路不引入响应式技术栈。
- ReAct 循环由 OryxOS 自己控制，不使用 Spring AI Agent 抽象作为运行时引擎。
- Spring AI/Spring AI Alibaba 可以负责模型连接、协议转换和 Tool Schema 生成，但**必须禁用 Spring AI 自动执行 Tool 的能力**。每次 Tool 调用必须且只能由 `ReActLoop` 和 `ToolExecutor` 执行一次。
- Provider 名称必须显式映射到 `ChatModel` 实例，不得通过按类型扫描 Bean 来推断 Provider 身份。
- Java 内置 Tool 和 MCP Tool 必须统一收敛到 `OryxTool`、`ToolRegistry` 和 `ToolExecutor`，ReAct 引擎不得依赖 Tool 来源。
- `Sandbox` 必须保持实现无关。核心阶段的 `WhitelistSandbox` 只做路径、可执行文件和域名白名单检查，不等于进程隔离。
- 核心阶段使用 SQLite 和 Spring Data JPA 保存 Session 与审计数据；最小长期记忆使用 Markdown 文件。
- `tool_invocations` 和 `llm_calls` 必须从第一天开始持久化，不能在后期从日志反向解析生成。
- 核心阶段 Provider 失败时直接返回错误；Fallback、Hedge Racing 和 Circuit Breaker 属于扩展阶段。

## 运行时架构

所有触发入口必须进入同一条处理链路：

```text
CLI / REST API / AgentScheduler
              ↓
          AgentService
              ↓
ReActLoop → PromptBuilder → ProviderService
    ↓
ToolExecutor → Sandbox → ToolRegistry → 内置 Tool / MCP Tool
              ↓
Session + tool_invocations + llm_calls
```

各层职责：

- **接入层**：CLI、REST Controller 和 Scheduler 只负责转换或发起请求。
- **引擎层**：`AgentService`、`ReActLoop`、`PromptBuilder` 和 `ToolExecutor` 负责统一编排。
- **能力层**：Provider、Memory 和 Tool 通过稳定抽象向引擎提供能力。
- **基础层**：负责 Agent/Profile 加载、Bootstrap/Skill 上下文、SQLite Repository、Workspace、配置和日志。

不得为 CLI、Web、Scheduler 或未来 Channel 建立平行执行链路。所有入口必须调用同一条 `AgentService` 链路，确保行为、持久化和审计记录一致。

每轮 ReAct 必须执行以下步骤：

1. 将用户消息追加到 Session。
2. 组装 Agent 指令、Bootstrap 上下文、已绑定 Skill 元数据、Memory、近期历史和可用 Tool Schema。
3. 调用选定的 Provider。
4. 如果没有 Tool Call，则返回最终结果。
5. 如果存在 Tool Call，则先校验再执行 Tool，持久化调用记录，将 Tool 结果追加到 Session，然后继续循环。
6. 达到配置的迭代上限后终止；设计默认值为 10 次。

核心链路按顺序执行多个 Tool Call。并行 Tool 调用、流式响应和 Agent 间委托属于扩展能力，除非新的已批准规格明确将其纳入当前范围。

## Agent 与 Workspace 模型

文件系统是 Agent 定义的唯一事实来源：

```text
.oryxos/agents/<name>/
├── AGENT.md
├── skills/       # 指向共享 Skill 的受控相对软链接
├── scripts/      # 可选的可信脚本
└── REFERENCE.md  # 可选的参考资料
```

- 一个目录定义一个 Agent。
- `AGENT.md` frontmatter 由 `AgentLoader.deriveProfile()` 转换成运行时 `Profile`；正文作为 Agent 指令注入系统提示词。
- Profile 是派生的运行时对象，不是第二份需要独立维护的 YAML 事实来源。
- 公共 Skill 位于 `.oryxos/skills/<name>/`。Agent 本地 `skills/` 下的软链接集合是绑定关系的唯一事实来源。
- 首次只注入已绑定 Skill 的元数据；`SKILL.md` 和关联资源通过已有 Tool 按需加载。
- Agent 目录和 Skill 都不是 Tool，不得注册到 `ToolRegistry`。
- Agent 本地脚本以 OryxOS 进程所属操作系统用户的权限运行。不得通过核心 Shell Tool 执行不可信或多租户代码；这类场景需要未来的容器或 MicroVM Runner。

## 持久化与审计边界

以下由用户维护、适合阅读和版本管理的数据应保存在文件系统中：

- Agent 目录
- Bootstrap 文件
- Skill
- MCP 配置
- Markdown Memory
- 日志和输出物

SQLite 用于保存运行时状态和审计记录，至少包括：

- Session 及序列化后的消息历史
- Tool Invocation，包括输入、结果或错误、成功状态和耗时
- LLM Call，包括 Provider、模型、Token 用量和耗时
- 调度进入已确认范围后，保存 Scheduled Task 和 Task Execution

不得把日志当作审计数据库，也不得在日志中记录密钥。无状态 Invoke 端点也必须有 Trace/Session 策略，确保其 LLM 和 Tool 活动可以审计。

## 安全约束

- 文件访问前必须解析并校验真实路径，覆盖目录穿越和软链接逃逸场景。
- Shell Tool 使用可执行文件加参数数组直接启动进程，不接受任意 Shell 命令字符串。
- HTTP 和通知请求发出前必须执行域名及网络策略检查，重定向不得绕过检查。
- 密钥从环境变量或已批准的 Secret 来源加载，不得写入 Agent frontmatter。
- Prompt、Tool 输入与输出、Memory 和审计记录都按敏感数据处理。
- 当配置的云端 Provider 会接收 Prompt 或 Tool 结果时，不得宣称数据完全留在企业内部。只有使用本地 Provider，或具备明确外发策略时，才能保证本地数据驻留。

## 开发流程

计划中的主体开发按照五个存在依赖关系的 User Story 推进：

```text
Provider → ReAct → (Memory ∥ Tool) → Web Service
```

首次跨模块开发应在 Spec-Kit Artifacts 创建后遵循其中的规格，并在每个 User Story 完成后运行 `/speckit.analyze`，检查 Constitution、Spec、Plan、Tasks 和代码之间是否发生漂移。后续小型增量可以使用普通 Issue/PR 流程。研发流程文档不得覆盖已经批准的需求或技术决策。

开始实现一个 User Story 前，必须按照当前已批准的发布基线核对验收标准。核心链路测试尤其需要证明：

- 每个 Tool 请求只执行一次。
- 消息和 Tool 结果按顺序累积。
- 达到迭代上限后循环能够终止。
- Provider 通过显式名称选择。
- Sandbox 拒绝后不会继续执行实际操作。
- Session、`tool_invocations` 和 `llm_calls` 跨越要求的持久化边界后仍然存在。
- CLI、REST 和 Scheduler 触发后产生一致的引擎行为。

## 常用命令

项目当前没有 Maven Wrapper，使用 Maven 3.9+ 执行命令：

```bash
# Build all modules and create the executable JAR
mvn clean package

# Run all tests
mvn test

# Test one module and its dependencies
mvn -pl <module> -am test

# Run one test class
mvn -pl <module> -Dtest=<TestClass> test

# Run one test method
mvn -pl <module> -Dtest=<TestClass>#<testMethod> test

# Build only the boot module and required dependencies
mvn -pl oryxos-boot -am package

# Start the packaged application
java -jar oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar

# Print the CLI version
java -jar oryxos-cli/target/oryxos-cli-0.1.0-SNAPSHOT-jar-with-dependencies.jar --version
```

Boot JAR 输出为 `oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar`；它已验证可以启动 Tomcat 并监听 8080，但当前没有业务 Controller，根路径返回 404 属于预期行为。CLI 可执行 JAR 由 Assembly 插件生成，无参数或 `--version` 都输出 Maven 项目版本。使用实际模块名和测试名替换占位符；添加 Maven Wrapper 后再统一把文档命令切换为 `./mvnw`。

网站命令独立执行：

```bash
# Install locked website dependencies
npm --prefix website ci

# Start the VitePress development server
npm --prefix website run dev

# Build the static website
npm --prefix website run build

# Preview the production website
npm --prefix website run preview
```
