# 开发状态

OryxOS 当前处于 **Pre-Alpha / 工程骨架**阶段。

## 已完成

- 产品定位和行业研究
- 需求分析和技术方案
- 九模块 Maven Reactor
- Java 21 编译和 Spring Boot 打包
- 可运行的 Boot 与 CLI 入口
- 开发可读日志与生产 JSON 日志
- 基于 `X-Trace-Id` 的 HTTP Trace 传播
- Actuator 健康探针、Metrics 与 Prometheus
- `/api/v1` 系统端点、OpenAPI 与 RFC 9457 错误响应
- Google Java Format、Checkstyle、SpotBugs 与安全工作流
- 初始中英文项目网站

## 路线图

开发理念是 **慢就是快，克制且聚焦**：先把单机运行时内核做扎实，再在其上逐步生长出分布式能力。

- **阶段一（当前）单机运行时内核**——五大核心能力、配置即 Agent、多 Agent 并存、REST API 与 MCP
- **阶段二（规划）底座分布式**——节点无状态化、状态外置、多副本部署
- **阶段三（愿景）跨节点 Agent 协作**——A2A、跨节点发现、委托与可靠异步协同
- **横向能力（伴随各阶段）**——多租户、SSO、完整审计、工具策略、可观测、Web 管理

## 下一步

1. Provider 抽象和显式模型映射
2. OryxOS 自主管理的 ReAct 循环
3. Memory 与 Tool 子系统
4. SQLite 持久化和审计记录
5. REST API 与 Scheduler
6. 端到端验收场景

## 尚未达到生产可用

认证、多租户、强 Sandbox 隔离、完整审计查询、企业 IM Channel 和高可用属于后续阶段。当前的白名单 Sandbox 设计不能描述为进程隔离。

## 协议

Apache License 2.0。
