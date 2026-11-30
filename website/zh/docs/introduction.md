# 项目介绍

OryxOS 是面向企业私有部署场景的 Java 原生 Agent OS 运行时，让多个业务 Agent 共享模型接入、推理循环、记忆、工具、会话、调度和审计基础设施。

> OryxOS 当前处于 **Pre-Alpha** 阶段。Maven 工程骨架已经可以构建和启动，下面描述的运行时能力仍在逐步实现。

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

- **核心阶段**：单节点运行时和最短完整 Agent 链路
- **扩展阶段**：身份、租户、Tool Policy、强隔离与高可用
- **社区阶段**：生态集成、SDK 和长期平台能力
