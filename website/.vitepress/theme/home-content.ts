export interface HomeContent {
  hero: {
    badge: string
    title: string
    tagline: string
    description: string
    actions: Array<{ label: string; href: string; primary?: boolean }>
    meta: string[]
    preview: {
      alt: string
      state: string
      kicker: string
      title: string
      concept: string
      sidebarLabel: string
      sidebarItems: string[]
      steps: Array<{ icon: string; label: string; detail: string }>
      logTitle: string
      logStatus: string
      lines: Array<{ tag: string; text: string }>
      footnote: string
      caption: string
    }
  }
  problems: {
    eyebrow: string
    title: string
    description: string
    points: Array<{ title: string; description: string }>
    comparisons: Array<{ label: string; positive: boolean; items: string[] }>
  }
  architecture: {
    eyebrow: string
    title: string
    description: string
    alt: string
    image: string
  }
  capabilities: {
    eyebrow: string
    title: string
    description: string
    items: Array<{
      icon: string
      title: string
      description: string
      status: string
      code: string
    }>
  }
  scenarios: {
    eyebrow: string
    title: string
    description: string
    items: Array<{ title: string; description: string }>
  }
  access: {
    eyebrow: string
    title: string
    description: string
    items: Array<{
      icon: string
      title: string
      description: string
      featured?: boolean
      lines: string[]
      badges: string[]
    }>
  }
  overview: {
    eyebrow: string
    title: string
    description: string
    groups: Array<{
      title: string
      rows: Array<{ key: string; value: string }>
    }>
  }
  cta: {
    badge: string
    title: string
    description: string
    command: string
    actions: Array<{ label: string; href: string; primary?: boolean }>
  }
}

export const enContent: HomeContent = {
  hero: {
    badge: 'Pre-Alpha · Engineering skeleton',
    title: 'OryxOS',
    tagline: 'The Java-native Agent OS enterprises can fully control.',
    description:
      'Run multiple business agents on shared provider, memory, tool, session, scheduling and audit infrastructure — deployed inside your own environment.',
    actions: [
      { label: 'Read the Docs', href: '/docs/introduction', primary: true },
      { label: 'View Architecture', href: '/docs/architecture' },
      { label: 'GitHub', href: 'https://github.com/gxstax/oryxos' },
    ],
    meta: ['JDK 21', 'Spring Boot 3', 'Private deployment', 'MCP-ready'],
    preview: {
      alt: 'Conceptual diagram of the planned OryxOS runtime path, not a working product interface',
      state: 'DESIGN PREVIEW',
      kicker: 'SHARED RUNTIME / CONCEPT',
      title: 'One path for every agent.',
      concept: 'PLANNED ARCHITECTURE',
      sidebarLabel: 'WORKSPACE',
      sidebarItems: ['◇  AgentService', '↗  Providers', '⌘  Tools', '▤  Sessions'],
      steps: [
        { icon: '↗', label: 'Trigger', detail: 'CLI · API · Schedule' },
        { icon: '◇', label: 'AgentService', detail: 'One entry point' },
        { icon: '◎', label: 'ReActLoop', detail: 'Reason · Act · Observe' },
        { icon: '⌘', label: 'Capabilities', detail: 'Provider · Memory · Tool' },
      ],
      logTitle: 'DESIGN CONTRACT',
      logStatus: 'CORE PATH',
      lines: [
        { tag: '01 / ROUTE', text: 'All triggers converge on AgentService' },
        { tag: '02 / EXECUTE', text: 'Tool calls pass through one executor' },
        { tag: '03 / RECORD', text: 'Sessions and calls persist to SQLite' },
      ],
      footnote: 'AGENT DEFINITIONS IN FILES   /   RUNTIME STATE IN SQLITE',
      caption: 'Architecture concept · The runtime features shown above are planned, not yet available.',
    },
  },
  problems: {
    eyebrow: 'WHY ORYXOS',
    title: 'Agent demos are easy. Enterprise operations are not.',
    description:
      'Every team should not rebuild model access, tool execution, memory, sessions, security boundaries and audit trails for every agent.',
    points: [
      {
        title: 'Repeated infrastructure',
        description:
          'Independent agent backends duplicate the same runtime concerns and become isolated systems that are difficult to operate.',
      },
      {
        title: 'Production governance',
        description:
          'Private deployment, enterprise integration, least privilege and traceability must be designed into the runtime from day one.',
      },
    ],
    comparisons: [
      {
        label: 'TODAY',
        positive: false,
        items: [
          'A separate backend for every agent',
          'Provider and tool logic coupled to business code',
          'Scattered sessions, memory and logs',
          'Security and audit added after deployment',
        ],
      },
      {
        label: 'WITH ORYXOS',
        positive: true,
        items: [
          'One runtime for many business agents',
          'Explicit provider and tool abstractions',
          'Shared session, memory and audit foundations',
          'Private and governable by design',
        ],
      },
    ],
  },
  architecture: {
    eyebrow: 'ONE RUNTIME PATH',
    title: 'Every trigger enters the same engine.',
    description:
      'CLI, REST and scheduled tasks converge on AgentService and the OryxOS-managed ReAct loop. Capabilities stay replaceable behind stable boundaries.',
    alt: 'OryxOS architecture showing access, engine, capability and infrastructure layers',
    image: '/architecture-en.svg',
  },
  capabilities: {
    eyebrow: 'RUNTIME FOUNDATIONS',
    title: 'The smallest complete path for enterprise agents.',
    description:
      'The current repository is an engineering skeleton. These cards describe the approved core direction, not completed product features.',
    items: [
      {
        icon: '01',
        title: 'Provider + ReAct',
        description:
          'Explicit provider mapping and an OryxOS-owned reasoning loop keep model and tool execution predictable.',
        status: 'PLANNED',
        code: `provider:\n  name: deepseek\n  model: deepseek-chat\n\nsettings:\n  max_iterations: 10`,
      },
      {
        icon: '02',
        title: 'Memory + Session',
        description:
          'Conversation history and long-term Markdown memory create continuity without hiding persistence decisions.',
        status: 'PLANNED',
        code: `session:\n  store: sqlite\n  max_history_turns: 20\n\nmemory:\n  long_term: MEMORY.md`,
      },
      {
        icon: '03',
        title: 'Tool + Sandbox',
        description:
          'Built-in and MCP tools converge through one registry, executor, policy boundary and audit path.',
        status: 'PLANNED',
        code: `tools:\n  - read_file\n  - http_get\n  - notify\n\nsandbox:\n  mode: whitelist`,
      },
    ],
  },
  scenarios: {
    eyebrow: 'BUILT FOR REAL WORK',
    title: 'One platform, many enterprise agents.',
    description:
      'OryxOS is designed as a shared runtime foundation. Individual scenarios remain configurable and independently governed.',
    items: [
      { title: 'Operations', description: 'Inspect alerts and logs, invoke approved remediation tools and report every action.' },
      { title: 'Knowledge', description: 'Search internal material and produce answers that preserve enterprise context.' },
      { title: 'Sales', description: 'Combine CRM, company and knowledge data into a concise account briefing.' },
      { title: 'Engineering', description: 'Connect code, issue, CI and documentation systems through controlled tools.' },
      { title: 'Customer service', description: 'Share model, memory and tool infrastructure across support agents.' },
      { title: 'Human resources', description: 'Provide policy guidance while keeping identity and access boundaries explicit.' },
      { title: 'Data analysis', description: 'Turn natural-language questions into governed data and reporting operations.' },
      { title: 'Scheduled digests', description: 'Run agents on a schedule and deliver auditable reports without manual triggers.' },
    ],
  },
  access: {
    eyebrow: 'THREE WAYS TO EXTEND',
    title: 'Start with configuration. Add code only when needed.',
    description:
      'Agent definitions, open protocols and native Java integration cover different levels of customization without fragmenting the runtime.',
    items: [
      {
        icon: 'A',
        title: 'Agent directory',
        description: 'Define identity, provider, tools and runtime settings in a versionable directory.',
        lines: ['.oryxos/agents/<name>/', 'AGENT.md + skills/ + scripts/'],
        badges: ['Markdown', 'Git-friendly'],
      },
      {
        icon: 'M',
        title: 'MCP and Java tools',
        description: 'Reuse an MCP server or integrate deeply with a Spring-managed Java tool.',
        featured: true,
        lines: ['mcp_servers.yaml', '@Tool Spring Bean'],
        badges: ['Any language', 'Java native'],
      },
      {
        icon: '→',
        title: 'CLI and REST',
        description: 'Use the local command line or embed agents into existing enterprise applications.',
        lines: ['oryxos chat', 'POST /api/v1/agents/{name}/invoke'],
        badges: ['Picocli', 'HTTP'],
      },
    ],
  },
  overview: {
    eyebrow: 'SYSTEM AT A GLANCE',
    title: 'Clear contracts from entry point to infrastructure.',
    description:
      'The project keeps runtime responsibilities explicit so future governance can grow without replacing the core engine.',
    groups: [
      {
        title: 'Core runtime',
        rows: [
          { key: 'AgentService', value: 'One orchestration path for every trigger' },
          { key: 'ReActLoop', value: 'Reason, act and observe under an iteration limit' },
          { key: 'PromptBuilder', value: 'Instructions, memory, history and tool schemas' },
        ],
      },
      {
        title: 'Shared capabilities',
        rows: [
          { key: 'ProviderService', value: 'Explicit model selection and call records' },
          { key: 'MemoryService', value: 'Session and long-term context' },
          { key: 'Tool subsystem', value: 'Registry, executor, sandbox and audit' },
        ],
      },
      {
        title: 'Delivery boundary',
        rows: [
          { key: 'Core', value: 'Single-node runtime and shortest complete path' },
          { key: 'Extension', value: 'Identity, tenancy, policy and strong isolation' },
          { key: 'Current', value: 'Buildable skeleton; business capabilities pending' },
        ],
      },
    ],
  },
  cta: {
    badge: 'BUILD FROM THE SKELETON',
    title: 'Follow OryxOS as the runtime takes shape.',
    description:
      'The nine-module Maven reactor builds today. Provider, ReAct, memory, tools and APIs will be implemented incrementally against the published design.',
    command: 'mvn clean package',
    actions: [
      { label: 'Quick Start', href: '/docs/quick-start', primary: true },
      { label: 'GitHub', href: 'https://github.com/gxstax/oryxos' },
    ],
  },
}

export const zhContent: HomeContent = {
  hero: {
    badge: 'Pre-Alpha · 工程骨架',
    title: 'OryxOS',
    tagline: '企业完全掌控的 Java 原生 Agent OS。',
    description:
      '让多个业务 Agent 共享模型、记忆、工具、会话、调度和审计基础设施，并部署在企业自己的环境中。',
    actions: [
      { label: '阅读文档', href: '/zh/docs/introduction', primary: true },
      { label: '查看架构', href: '/zh/docs/architecture' },
      { label: 'GitHub', href: 'https://github.com/gxstax/oryxos' },
    ],
    meta: ['JDK 21', 'Spring Boot 3', '私有化部署', 'MCP-ready'],
    preview: {
      alt: 'OryxOS 规划中的统一运行链路概念图，并非可用的产品界面',
      state: '设计预览',
      kicker: '共享运行时 / 概念演示',
      title: '每个 Agent，同一条运行链路。',
      concept: '规划中的架构',
      sidebarLabel: '工作区',
      sidebarItems: ['◇  AgentService', '↗  模型服务', '⌘  工具', '▤  会话'],
      steps: [
        { icon: '↗', label: '触发入口', detail: 'CLI · API · 调度' },
        { icon: '◇', label: 'AgentService', detail: '统一入口' },
        { icon: '◎', label: 'ReActLoop', detail: '思考 · 行动 · 观察' },
        { icon: '⌘', label: '共享能力', detail: '模型 · 记忆 · 工具' },
      ],
      logTitle: '设计契约',
      logStatus: '核心链路',
      lines: [
        { tag: '01 / 入口', text: '所有触发入口汇聚到 AgentService' },
        { tag: '02 / 执行', text: 'Tool 调用统一经过执行器' },
        { tag: '03 / 留痕', text: 'Session 与调用记录持久化到 SQLite' },
      ],
      footnote: 'AGENT 定义存于文件   /   运行状态存于 SQLITE',
      caption: '架构概念图 · 图中运行时能力仍在规划中，尚未作为产品提供。',
    },
  },
  problems: {
    eyebrow: '为什么选择 ORYXOS',
    title: '做出 Agent Demo 很容易，让它在企业里稳定运行并不容易。',
    description:
      '模型接入、工具执行、记忆、会话、安全边界和审计，不应该由每个业务团队为每个 Agent 重复建设。',
    points: [
      {
        title: '基础设施重复建设',
        description: '独立 Agent 后端重复实现相同能力，最终形成难以统一运维和治理的孤岛。',
      },
      {
        title: '生产治理困难',
        description: '私有部署、企业集成、最小权限和全程留痕必须从运行时第一天开始设计。',
      },
    ],
    comparisons: [
      {
        label: '现状',
        positive: false,
        items: ['每个 Agent 一套后端', 'Provider 和 Tool 与业务耦合', 'Session、Memory 和日志分散', '上线后再补安全与审计'],
      },
      {
        label: '使用 ORYXOS',
        positive: true,
        items: ['一个底座承载多个业务 Agent', '显式 Provider 与 Tool 抽象', '共享 Session、Memory 和审计地基', '从设计开始私有、可控、可治理'],
      },
    ],
  },
  architecture: {
    eyebrow: '统一运行链路',
    title: '所有触发入口进入同一套引擎。',
    description:
      'CLI、REST 和定时任务统一进入 AgentService 与 OryxOS 自主管理的 ReAct 循环，能力通过稳定边界保持可替换。',
    alt: 'OryxOS 接入层、引擎层、能力层和基础设施层架构图',
    image: '/architecture.svg',
  },
  capabilities: {
    eyebrow: '运行时地基',
    title: '企业 Agent 最短且完整的运行链路。',
    description: '当前仓库仍是工程骨架。以下内容表示已经确定的核心方向，不代表产品功能已经完成。',
    items: [
      {
        icon: '01',
        title: 'Provider + ReAct',
        description: '显式模型映射和 OryxOS 自主管理的循环，让模型调用和工具执行保持可预测。',
        status: '规划中',
        code: `provider:\n  name: deepseek\n  model: deepseek-chat\n\nsettings:\n  max_iterations: 10`,
      },
      {
        icon: '02',
        title: 'Memory + Session',
        description: '会话历史与 Markdown 长期记忆提供连续上下文，同时保持存储决策透明。',
        status: '规划中',
        code: `session:\n  store: sqlite\n  max_history_turns: 20\n\nmemory:\n  long_term: MEMORY.md`,
      },
      {
        icon: '03',
        title: 'Tool + Sandbox',
        description: '内置 Tool 与 MCP Tool 统一经过注册、执行、权限校验和审计链路。',
        status: '规划中',
        code: `tools:\n  - read_file\n  - http_get\n  - notify\n\nsandbox:\n  mode: whitelist`,
      },
    ],
  },
  scenarios: {
    eyebrow: '面向真实业务',
    title: '一个平台，承载多种企业 Agent。',
    description: 'OryxOS 提供共享运行底座，每个业务场景保持独立配置、独立授权和独立治理。',
    items: [
      { title: '运维助手', description: '分析告警与日志，调用经过授权的恢复工具，并记录完整处理过程。' },
      { title: '知识管理', description: '检索企业内部资料，在保留企业上下文的前提下生成回答。' },
      { title: '销售助手', description: '组合 CRM、企业信息和知识库，为客户拜访生成简报。' },
      { title: '研发助手', description: '通过受控 Tool 连接代码、Issue、CI 和内部文档。' },
      { title: '客户服务', description: '让多个客服 Agent 共享模型、记忆和工具基础设施。' },
      { title: '人力资源', description: '在明确身份与权限边界下提供制度和流程指引。' },
      { title: '数据分析', description: '把自然语言问题转换为可治理的数据查询和报告流程。' },
      { title: '自动日报', description: '由 Scheduler 定时触发 Agent，自动生成并发送可审计报告。' },
    ],
  },
  access: {
    eyebrow: '三种扩展方式',
    title: '先使用配置，确有需要时再编写代码。',
    description: 'Agent 目录、开放协议和 Java 原生集成覆盖不同扩展深度，同时保持运行时统一。',
    items: [
      {
        icon: 'A',
        title: 'Agent 目录',
        description: '在可版本管理的目录中定义身份、Provider、Tool 和运行参数。',
        lines: ['.oryxos/agents/<name>/', 'AGENT.md + skills/ + scripts/'],
        badges: ['Markdown', 'Git-friendly'],
      },
      {
        icon: 'M',
        title: 'MCP 与 Java Tool',
        description: '复用已有 MCP Server，或通过 Spring 管理的 Java Tool 深度集成。',
        featured: true,
        lines: ['mcp_servers.yaml', '@Tool Spring Bean'],
        badges: ['任意语言', 'Java 原生'],
      },
      {
        icon: '→',
        title: 'CLI 与 REST',
        description: '通过本地命令行使用 Agent，或嵌入企业现有业务系统。',
        lines: ['oryxos chat', 'POST /api/v1/agents/{name}/invoke'],
        badges: ['Picocli', 'HTTP'],
      },
    ],
  },
  overview: {
    eyebrow: '系统速览',
    title: '从接入入口到基础设施，每一层职责清晰。',
    description: '明确运行时边界，让未来企业治理能力可以持续生长，而不需要推翻核心引擎。',
    groups: [
      {
        title: '核心运行时',
        rows: [
          { key: 'AgentService', value: '所有触发入口共用一条编排链路' },
          { key: 'ReActLoop', value: '在迭代上限内完成思考、行动和观察' },
          { key: 'PromptBuilder', value: '组装指令、记忆、历史和 Tool Schema' },
        ],
      },
      {
        title: '共享能力',
        rows: [
          { key: 'ProviderService', value: '显式选择模型并记录调用' },
          { key: 'MemoryService', value: '管理 Session 和长期上下文' },
          { key: 'Tool 子系统', value: '注册、执行、Sandbox 与审计' },
        ],
      },
      {
        title: '交付边界',
        rows: [
          { key: '核心阶段', value: '单节点运行时和最短完整链路' },
          { key: '扩展阶段', value: '身份、租户、策略和强隔离' },
          { key: '当前状态', value: '工程骨架可构建，业务能力待实现' },
        ],
      },
    ],
  },
  cta: {
    badge: '从工程骨架开始',
    title: '见证 OryxOS 运行时逐步成形。',
    description: '九模块 Maven Reactor 已经可以构建，Provider、ReAct、Memory、Tool 和 API 将按照公开方案逐步实现。',
    command: 'mvn clean package',
    actions: [
      { label: '快速开始', href: '/zh/docs/quick-start', primary: true },
      { label: 'GitHub', href: 'https://github.com/gxstax/oryxos' },
    ],
  },
}
