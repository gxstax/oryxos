export interface HomeAction {
  label: string
  href: string
  primary?: boolean
}

export interface HomeContent {
  labels: {
    planned: string
    target: string
    current: string
    architectureImage: string
  }
  hero: {
    badge: string
    title: string
    tagline: string
    description: string
    actions: HomeAction[]
    meta: string[]
    signalLabel: string
    signals: Array<{ key: string; value: string; state: 'ready' | 'planned' }>
  }
  formula: {
    eyebrow: string
    ingredients: string[]
    result: string
    caption: string
  }
  rationale: {
    eyebrow: string
    title: string
    description: string
    items: Array<{ index: string; title: string; description: string; note: string }>
  }
  architecture: {
    eyebrow: string
    title: string
    description: string
    alt: string
    layers: Array<{ index: string; name: string; detail: string }>
  }
  capabilities: {
    eyebrow: string
    title: string
    description: string
    items: Array<{ index: string; title: string; description: string; detail: string }>
  }
  principles: {
    eyebrow: string
    title: string
    description: string
    items: Array<{ title: string; description: string }>
    securityTitle: string
    securityDescription: string
    securityItems: Array<{ key: string; title: string; description: string }>
  }
  scenarios: {
    eyebrow: string
    title: string
    description: string
    items: Array<{ title: string; description: string }>
  }
  progress: {
    eyebrow: string
    title: string
    description: string
    readyTitle: string
    readyItems: string[]
    plannedTitle: string
    plannedItems: string[]
    commandsTitle: string
    commands: Array<{ label: string; command: string }>
    note: string
  }
  cta: {
    eyebrow: string
    title: string
    description: string
    actions: HomeAction[]
  }
  footer: {
    note: string
    links: HomeAction[]
  }
}

export const enContent: HomeContent = {
  labels: {
    planned: 'PLANNED',
    target: 'TARGET SCENARIO',
    current: 'CURRENT',
    architectureImage: 'Open architecture document',
  },
  hero: {
    badge: 'PRE-ALPHA · ENGINEERING FOUNDATION',
    title: 'OryxOS',
    tagline: 'Turn natural language into a team of working agents.',
    description:
      'OryxOS is an Agent Harness OS for private deployment — one directory defines an agent, one foundation runs a fleet of them. Model access, memory, tools, security and audit are shared, and your data never leaves your infrastructure.',
    actions: [
      { label: 'Explore the architecture', href: '/docs/architecture', primary: true },
      { label: 'Read the documentation', href: '/docs/introduction' },
      { label: 'View on GitHub', href: 'https://github.com/gxstax/oryxos' },
    ],
    meta: ['Java 21', 'Spring Boot 3', 'Maven reactor', 'Private deployment'],
    signalLabel: 'Repository signal',
    signals: [
      { key: 'Build system', value: '9-module Maven reactor', state: 'ready' },
      { key: 'Application', value: 'Runnable Boot fat JAR', state: 'ready' },
      { key: 'Operations', value: 'Actuator health endpoint', state: 'ready' },
      { key: 'Agent runtime', value: 'Core capabilities pending', state: 'planned' },
    ],
  },
  formula: {
    eyebrow: 'THE NORTH STAR',
    ingredients: ['Natural language (md)', 'Memory', 'Tool', 'MCP', 'Skill', 'Knowledge', 'Notify'],
    result: 'One Agent',
    caption: 'One directory defines an agent, one foundation runs a fleet of them — private deployment, data stays in.',
  },
  rationale: {
    eyebrow: 'WHY AN AGENT HARNESS OS',
    title: 'Agents stall at demo. Four walls stand in the way.',
    description:
      'Every company has work for agents, but four walls keep them stuck at the demo stage. OryxOS removes all four.',
    items: [
      {
        index: '01',
        title: 'Defining an agent means writing code',
        description: 'The people who know the business best are the ones who cannot build it.',
        note: 'Natural-language definition',
      },
      {
        index: '02',
        title: 'The cloud wants your data',
        description: 'Compliance blocks the platforms that require your data to leave your control.',
        note: 'Private deployment',
      },
      {
        index: '03',
        title: 'Execution is a black box',
        description: 'No audit, no allowlist, no approval — too risky to run in production.',
        note: 'Full audit + sandbox',
      },
      {
        index: '04',
        title: 'Running many is harder than one',
        description: 'Nobody hands you the operating-system layer for a fleet of agents.',
        note: 'Lifecycle & governance',
      },
    ],
  },
  architecture: {
    eyebrow: 'SYSTEM BLUEPRINT',
    title: 'One execution path, four explicit layers.',
    description:
      'Every trigger is intended to enter the same engine. Runtime capabilities stay behind contracts, while workspace and persistence form an auditable foundation.',
    alt: 'OryxOS architecture with access, engine, capability and foundation layers',
    layers: [
      { index: '01', name: 'Access', detail: 'CLI, REST, scheduler and enterprise channels normalize incoming work.' },
      { index: '02', name: 'Engine', detail: 'AgentService, ReActLoop, PromptBuilder and ToolExecutor own orchestration.' },
      { index: '03', name: 'Capabilities', detail: 'Provider, memory and tools are replaceable behind core contracts.' },
      { index: '04', name: 'Foundation', detail: 'Agent definitions, skills, sessions, persistence, audit and configuration.' },
    ],
  },
  capabilities: {
    eyebrow: 'CORE RUNTIME ROADMAP',
    title: 'Five capabilities form the planned runtime kernel.',
    description:
      'These are approved architecture, not completed product features. The current repository contains the engineering foundation required to implement them.',
    items: [
      {
        index: '01',
        title: 'Connect LLMs',
        description: 'Unify cloud and local models behind a Provider abstraction — agents never hard-code a vendor.',
        detail: 'Multiple providers are routed by explicit mapping.',
      },
      {
        index: '02',
        title: 'ReAct loop',
        description: 'The reasoning engine OryxOS owns: think, call tools, observe, repeat until the job is done.',
        detail: 'Automatic Spring AI tool execution stays disabled.',
      },
      {
        index: '03',
        title: 'Memory',
        description: 'Keep state across conversations with session memory plus long-term, file-based memory.',
        detail: 'Vector recall is reserved as an upgrade path.',
      },
      {
        index: '04',
        title: 'Tools',
        description: 'Operate the outside world through built-in tools and a three-tier extension path.',
        detail: 'Zero-code, low-code and deep-code integration.',
      },
      {
        index: '05',
        title: 'External service',
        description: 'Expose every capability through a REST API that any language can call.',
        detail: 'CLI and HTTP reuse the same AgentService path.',
      },
    ],
  },
  principles: {
    eyebrow: 'NON-NEGOTIABLE DESIGN',
    title: 'Control is a property of the architecture, not a later add-on.',
    description:
      'OryxOS keeps its critical runtime decisions explicit so the system can remain understandable under enterprise constraints.',
    items: [
      { title: 'Self-managed ReAct', description: 'The central loop belongs to OryxOS and remains directly customizable.' },
      { title: 'Narrow Spring AI boundary', description: 'Use protocol conversion and schema generation, never automatic tool execution.' },
      { title: 'Explicit provider mapping', description: 'Provider names map directly to model clients; bean type scanning is not routing.' },
      { title: 'Synchronous by design', description: 'Blocking code stays simple while Java 21 virtual threads carry concurrency.' },
      { title: 'Audit from day one', description: 'LLM calls and tool invocations are planned as persistent records, not log reconstruction.' },
      { title: 'Policy before resources', description: 'Tool Policy decides whether a tool is allowed; Sandbox constrains what it can touch.' },
      { title: 'One directory, one agent', description: 'AGENT.md and adjacent resources form a reviewable, portable business asset.' },
      { title: 'Progressive skill disclosure', description: 'Prompts receive metadata first; skill content and resources load only when needed.' },
    ],
    securityTitle: 'Two independent control planes',
    securityDescription:
      'Permission and isolation solve different problems. Passing policy must never bypass the resource boundary.',
    securityItems: [
      { key: '01', title: 'Tool Policy', description: 'Can this agent call this tool?' },
      { key: '02', title: 'Sandbox', description: 'Which files, commands, domains or endpoints can execution reach?' },
      { key: '03', title: 'Audit', description: 'What was requested, executed, returned and how long did it take?' },
    ],
  },
  scenarios: {
    eyebrow: 'TARGET SCENARIOS',
    title: 'A shared foundation for work across the enterprise.',
    description:
      'These are intended application areas for the future runtime. They are not shipped solution packages in the current Pre-Alpha repository.',
    items: [
      { title: 'Operations', description: 'Investigate alerts, inspect logs and invoke approved remediation steps.' },
      { title: 'Knowledge', description: 'Search internal material and answer with enterprise context.' },
      { title: 'Sales', description: 'Combine account, CRM and knowledge data into useful briefs.' },
      { title: 'Engineering', description: 'Connect code, issues, CI and documentation through controlled tools.' },
      { title: 'Customer service', description: 'Share runtime infrastructure across specialized support agents.' },
      { title: 'Human resources', description: 'Guide employees through policy and process with explicit access boundaries.' },
      { title: 'Data analysis', description: 'Turn questions into governed queries, analysis and reporting tasks.' },
      { title: 'Automated digests', description: 'Generate scheduled, traceable reports without a manual trigger.' },
    ],
  },
  progress: {
    eyebrow: 'WHAT RUNS TODAY',
    title: 'The engineering foundation is real. The Agent OS is still being built.',
    description:
      'The repository currently validates module boundaries, packaging, startup and operational entry points. It is not yet a usable or production-ready Agent OS release.',
    readyTitle: 'Available now',
    readyItems: [
      'Nine-module Maven reactor on Java 21',
      'Runnable Boot and CLI artifacts',
      'Structured logs and HTTP trace propagation',
      'Actuator, Prometheus and Kubernetes probes',
      'OpenAPI, RFC 9457 errors and quality gates',
    ],
    plannedTitle: 'Still to implement',
    plannedItems: [
      'Provider integration and explicit routing',
      'ReAct, prompt and tool execution path',
      'Memory, sessions and persistence',
      'Tool, MCP, policy and sandbox behavior',
      'Business REST APIs and end-to-end scenarios',
    ],
    commandsTitle: 'Verify the current foundation',
    commands: [
      { label: 'Build the reactor', command: 'mvn clean package' },
      { label: 'Start the Boot application', command: 'java -jar oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar' },
      { label: 'Print the CLI version', command: 'java -jar oryxos-cli/target/oryxos-cli-0.1.0-SNAPSHOT-executable.jar --version' },
      { label: 'Check application health', command: 'curl http://localhost:8080/actuator/health' },
    ],
    note: 'Expected stage: Pre-Alpha / engineering foundation. Provider, ReAct, Memory, Tool and business Web capabilities remain planned.',
  },
  cta: {
    eyebrow: 'FOLLOW THE BUILD',
    title: 'Start with the architecture. Track the runtime as it becomes real.',
    description:
      'Read the current design and development status before evaluating OryxOS for an enterprise use case.',
    actions: [
      { label: 'Read the quick start', href: '/docs/quick-start', primary: true },
      { label: 'Review development status', href: '/docs/development-status' },
      { label: 'Open GitHub', href: 'https://github.com/gxstax/oryxos' },
    ],
  },
  footer: {
    note: 'Agent Harness OS · Pre-Alpha engineering foundation',
    links: [
      { label: 'Documentation', href: '/docs/introduction' },
      { label: 'Architecture', href: '/docs/architecture' },
      { label: 'GitHub', href: 'https://github.com/gxstax/oryxos' },
    ],
  },
}

export const zhContent: HomeContent = {
  labels: {
    planned: '规划中',
    target: '目标场景',
    current: '当前',
    architectureImage: '打开架构文档',
  },
  hero: {
    badge: 'PRE-ALPHA · 工程地基阶段',
    title: 'OryxOS',
    tagline: '用一句自然语言，跑起来一支 Agent 团队。',
    description:
      '面向私有部署的 Agent Harness OS——一个目录定义一个 Agent，一个底座运行一群 Agent。共享模型接入、记忆、工具、安全与审计，数据不出域。',
    actions: [
      { label: '了解系统架构', href: '/zh/docs/architecture', primary: true },
      { label: '阅读项目文档', href: '/zh/docs/introduction' },
      { label: '访问 GitHub', href: 'https://github.com/gxstax/oryxos' },
    ],
    meta: ['Java 21', 'Spring Boot 3', 'Maven 多模块', '私有化部署'],
    signalLabel: '仓库现状',
    signals: [
      { key: '构建系统', value: '9 模块 Maven Reactor', state: 'ready' },
      { key: '应用产物', value: 'Boot Fat JAR 可运行', state: 'ready' },
      { key: '运行状态', value: 'Actuator 健康端点可用', state: 'ready' },
      { key: 'Agent 运行时', value: '核心业务能力待实现', state: 'planned' },
    ],
  },
  formula: {
    eyebrow: '北极星公式',
    ingredients: ['自然语言(md)', 'Memory', 'Tool', 'MCP', 'Skill', '知识库', 'Notify'],
    result: '一个 Agent',
    caption: '一个目录定义一个 Agent，一个底座运行一群 Agent，私有部署，数据不出域。',
  },
  rationale: {
    eyebrow: '为什么是 AGENT HARNESS OS',
    title: 'Agent 大多停在 demo，卡在四道门槛上。',
    description: '每家公司都有该交给 Agent 的活，但四道门槛把 Agent 卡在了 demo 阶段。OryxOS 一次拆掉这四道门槛。',
    items: [
      {
        index: '01',
        title: '定义 Agent 要写代码',
        description: '最懂业务的人反而做不了，因为定义一个 Agent 要会写代码。',
        note: '自然语言定义',
      },
      {
        index: '02',
        title: '数据要被平台拿走',
        description: '云平台要把数据拿走，合规过不去，企业不敢用。',
        note: '私有部署',
      },
      {
        index: '03',
        title: '执行是黑盒',
        description: '没有审计、没有白名单、没有人审批，企业不敢上生产。',
        note: '全链路审计 + 沙箱',
      },
      {
        index: '04',
        title: '跑一群比跑一个难',
        description: '跑通一个容易，但没有人把「一群 Agent 的操作系统」这一层交给你。',
        note: '生命周期与治理',
      },
    ],
  },
  architecture: {
    eyebrow: '系统蓝图',
    title: '一条执行链路，四层明确边界。',
    description:
      '所有触发入口最终进入同一引擎；Provider、Memory 和 Tool 隔着契约保持可替换；Workspace、持久化和审计构成可检查的基础层。',
    alt: 'OryxOS 接入层、引擎层、能力层与基础层架构图',
    layers: [
      { index: '01', name: '接入层', detail: 'CLI、REST、调度器和企业渠道统一转换外部请求。' },
      { index: '02', name: '引擎层', detail: 'AgentService、ReActLoop、PromptBuilder 与 ToolExecutor 负责统一编排。' },
      { index: '03', name: '能力层', detail: 'Provider、Memory、Tool 通过核心契约保持可替换。' },
      { index: '04', name: '基础层', detail: 'Agent、Skill、Session、持久化、审计和配置共同托底。' },
    ],
  },
  capabilities: {
    eyebrow: '核心运行时路线图',
    title: '五大能力组成规划中的运行时内核。',
    description:
      '以下是已经确认的架构方向，不是当前已经交付的产品功能。仓库现在具备的是支撑后续实现的工程地基。',
    items: [
      {
        index: '01',
        title: '对接 LLM',
        description: '通过 Provider 抽象统一对接主流大模型，Agent 不感知具体厂商，运行时切换无锁定。',
        detail: '多 Provider 并存通过显式映射区分。',
      },
      {
        index: '02',
        title: 'ReAct 循环',
        description: '自实现的推理引擎：LLM 思考、调工具、观察回填、循环直到完成。',
        detail: '始终禁用 Spring AI 自动 Tool 执行。',
      },
      {
        index: '03',
        title: '记忆',
        description: '会话记忆加长期记忆两层，让 Agent 跨对话保留状态。',
        detail: '长期记忆用文件形态，预留向量检索升级。',
      },
      {
        index: '04',
        title: '工具体系',
        description: '内置文件、Shell、HTTP 等工具，三档扩展按门槛自由选择。',
        detail: '零代码 / 轻代码 / 重代码三档接入。',
      },
      {
        index: '05',
        title: '对外服务',
        description: '所有能力通过 REST API 对外暴露，任何语言都可集成。',
        detail: 'CLI 与 HTTP 复用同一 AgentService 链路。',
      },
    ],
  },
  principles: {
    eyebrow: '不可违背的设计',
    title: '可控不是后加功能，而是架构本身的属性。',
    description: 'OryxOS 把关键运行时决策保持显式，以便系统在企业约束下仍然容易理解、验证和演进。',
    items: [
      { title: '自实现 ReAct', description: '核心循环由 OryxOS 掌控，保留直接定制空间。' },
      { title: '收窄 Spring AI 边界', description: '只用协议转换和 Schema 生成，不使用自动 Tool 执行。' },
      { title: 'Provider 显式映射', description: '名称直接映射模型客户端，不靠 Bean 类型扫描路由。' },
      { title: '同步阻塞模型', description: '用直观同步代码配合 Java 21 Virtual Thread 承载并发。' },
      { title: '审计 Day One', description: 'LLM 与 Tool 调用计划直接落库，不依赖事后反解析日志。' },
      { title: 'Policy 与 Sandbox 分层', description: '策略决定能否调用，Sandbox 限制调用可接触的资源。' },
      { title: '一个目录一个 Agent', description: 'AGENT.md 与相邻资源构成可审查、可迁移的业务资产。' },
      { title: 'Skill 渐进披露', description: '先注入元数据，命中后才按需读取正文、参考和脚本。' },
    ],
    securityTitle: '三段独立治理链路',
    securityDescription: '权限与隔离解决不同问题。通过策略检查，绝不意味着可以绕过资源边界。',
    securityItems: [
      { key: '01', title: 'Tool Policy', description: '这个 Agent 是否可以调用这个 Tool？' },
      { key: '02', title: 'Sandbox', description: '执行过程可以访问哪些文件、命令、域名或端点？' },
      { key: '03', title: '审计', description: '请求了什么、执行了什么、返回了什么、耗时多久？' },
    ],
  },
  scenarios: {
    eyebrow: '目标场景',
    title: '用一套共享地基承载企业不同工作。',
    description: '以下是未来运行时的目标应用方向，不是当前 Pre-Alpha 仓库已交付的解决方案套件。',
    items: [
      { title: '运维', description: '分析告警、检查日志，并执行经过授权的恢复步骤。' },
      { title: '知识', description: '检索内部资料，结合企业上下文生成回答。' },
      { title: '销售', description: '组合账户、CRM 与知识数据，生成有效客户简报。' },
      { title: '研发', description: '通过受控 Tool 连接代码、Issue、CI 和文档。' },
      { title: '客服', description: '让不同专业客服 Agent 共享统一运行时设施。' },
      { title: '人力', description: '在明确权限边界下提供制度和流程指引。' },
      { title: '数据分析', description: '把自然语言问题转换为可治理的查询、分析和报告任务。' },
      { title: '自动日报', description: '无需人工触发，定时生成可追踪、可审计的业务报告。' },
    ],
  },
  progress: {
    eyebrow: '当前可运行能力',
    title: '工程地基已经可运行，Agent OS 仍在建设中。',
    description: '当前仓库验证模块边界、打包、启动和运维入口；它还不是可用或可投入生产的 Agent OS 发行版。',
    readyTitle: '现在已经具备',
    readyItems: [
      '基于 Java 21 的 9 模块 Maven Reactor',
      '可运行的 Boot 与 CLI 产物',
      '结构化日志与 HTTP Trace 传播',
      'Actuator、Prometheus 与 Kubernetes 探针',
      'OpenAPI、RFC 9457 错误响应与质量门禁',
    ],
    plannedTitle: '仍待实现',
    plannedItems: [
      'Provider 集成与显式路由',
      'ReAct、Prompt 与 Tool 执行链路',
      'Memory、Session 与持久化',
      'Tool、MCP、策略与 Sandbox 行为',
      '业务 REST API 与端到端场景',
    ],
    commandsTitle: '验证当前工程地基',
    commands: [
      { label: '构建全部模块', command: 'mvn clean package' },
      { label: '启动 Boot 应用', command: 'java -jar oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar' },
      { label: '打印 CLI 版本', command: 'java -jar oryxos-cli/target/oryxos-cli-0.1.0-SNAPSHOT-executable.jar --version' },
      { label: '检查应用健康状态', command: 'curl http://localhost:8080/actuator/health' },
    ],
    note: '当前阶段：Pre-Alpha / 工程地基。Provider、ReAct、Memory、Tool 与业务 Web 能力仍处于规划待实现状态。',
  },
  cta: {
    eyebrow: '关注建设过程',
    title: '先从架构开始，持续见证运行时逐步落地。',
    description: '在评估 OryxOS 的企业应用价值之前，请先阅读当前设计与开发状态。',
    actions: [
      { label: '阅读快速开始', href: '/zh/docs/quick-start', primary: true },
      { label: '查看开发状态', href: '/zh/docs/development-status' },
      { label: '打开 GitHub', href: 'https://github.com/gxstax/oryxos' },
    ],
  },
  footer: {
    note: 'Agent Harness OS · Pre-Alpha 工程地基阶段',
    links: [
      { label: '项目文档', href: '/zh/docs/introduction' },
      { label: '系统架构', href: '/zh/docs/architecture' },
      { label: 'GitHub', href: 'https://github.com/gxstax/oryxos' },
    ],
  },
}
