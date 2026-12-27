# 项目介绍

OryxOS 是面向企业私有部署的 **Agent Harness OS**：你用一句自然语言发布任务——底座把它拆解、组织一支 Agent 团队、多个 Agent 分工协作、交付一个结果。

> OryxOS 当前处于 **Pre-Alpha** 阶段。Maven 工程骨架已经可以构建和启动，下面描述的运行时能力仍在逐步实现。

## 北极星公式

```text
自然语言(md) + Memory + Tool + MCP + Skill + 知识库 + Notify = 一个 Agent
```

一个目录定义一个 Agent，一个底座运行一群 Agent，私有部署，数据不出域。

## Agent runtime 与 Agent Harness OS

**Agent runtime** 让单个 Agent 跑起来：调用模型、执行工具、管理上下文、驱动推理循环。**Agent Harness OS** 在 runtime 之上，运行和治理一群 Agent——生命周期、统一的对外渠道与对内接入、统一的记忆、多租户与治理，以及分布式形态下的跨节点协作。OryxOS 是后者。

## 五大核心能力

1. **对接 LLM**——Provider 抽象统一对接云端与本地模型
2. **ReAct 循环**——自实现的推理引擎
3. **记忆**——会话记忆加长期记忆
4. **工具体系**——内置工具加三档扩展路径
5. **对外服务**——所有能力通过 REST 对外暴露

## OryxOS 提供什么

- CLI、REST API 和定时任务共用一条运行链路
- 不绑定云生态的显式 LLM Provider 抽象
- 由 OryxOS 自主管理的 ReAct 循环
- Session 和长期记忆基础能力
- 统一注册的内置 Tool 与 MCP Tool
- Sandbox 边界和结构化调用记录
- 面向企业 Java 系统的 Spring 原生集成方式

## 产品边界

OryxOS 专注运行时层，不做可视化工作流编排，也不定义显式多 Agent 流程图。工作流产品可以把 OryxOS 作为执行后端。

## 交付阶段

- **阶段一（当前）单机运行时内核**——五大核心能力、配置即 Agent、多 Agent 并存、REST API 与 MCP
- **阶段二（规划）底座分布式**——节点无状态化、状态外置、多副本部署
- **阶段三（愿景）跨节点 Agent 协作**——A2A、跨节点发现、委托与可靠异步协同
- **横向能力（伴随各阶段）**——多租户、SSO、完整审计、工具策略、可观测、Web 管理

## 协议

Apache License 2.0。
