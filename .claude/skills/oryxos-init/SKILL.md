---
name: oryxos-init
description: >-
  检查、补齐并验证 OryxOS 的企业级工程地基：JDK 21 + Maven 多模块骨架、结构化日志与 traceId、
  Actuator + Micrometer + Prometheus、Spring MVC + Virtual Thread、springdoc OpenAPI、
  RFC 9457 Problem Details、Google Java Format、静态质量检查、代码与依赖安全扫描、CI、
  pre-commit 和启动冒烟测试。当用户要求初始化项目、搭工程骨架、补日志监控、建立 HTTP/API
  规范、添加 Java 开发规范、安全检查或完成基础模块开发时使用。
---

# OryxOS 工程地基初始化

以**增量、幂等、非破坏、可验证**的方式建立 OryxOS 工程地基。先检查已有实现，只补缺失项；业务逻辑和五大核心能力不在本 Skill 范围内。

## 目标

完成后，OryxOS 应具备：

1. 可重复构建的 Java 21 Maven 多模块工程。
2. 可启动的 Spring Boot Fat JAR 和 Picocli 可执行 JAR。
3. 开发可读、生产结构化的日志与 HTTP traceId。
4. Actuator、Micrometer、Prometheus 和 Kubernetes 健康探针。
5. Spring MVC + Java 21 Virtual Thread HTTP 基线。
6. `/api/v1`、OpenAPI 和 RFC 9457 错误响应规范。
7. Google Java Format、测试和静态质量门禁。
8. 代码安全、依赖漏洞、密钥泄漏扫描。
9. 本地快速检查、CI 强制门禁和服务启动冒烟测试。

## 边界

本 Skill **不做**：

- 不实现 Provider、ReAct、Memory、Tool、Knowledge、Channel 等业务能力。
- 不引入 Spring WebFlux、Reactor 或 CompletableFuture 异步模型。
- 不使用 Spring AI 自动执行 Tool。
- 不创建业务数据库表；Flyway 迁移由对应 Feature 负责。
- 不硬编码 API Key、Token、密码或其他密钥。
- 不覆盖已有业务代码或无条件重写已有配置。
- 不自动执行 `git commit`、`git push` 或创建 PR。
- 不为了“统一”而给所有成功响应增加自定义 `ApiResponse<T>` 包装。

## OryxOS 固定约束

执行前读取并遵守仓库根目录 `CLAUDE.md`。以下默认值无需向用户重复确认：

- JDK：21。
- 构建：Maven 3.9+ 多模块。
- HTTP：Spring MVC + Virtual Thread。
- API 前缀：`/api/v1`。
- 启动模块：`oryxos-boot`。
- HTTP 模块：`oryxos-web`。
- 跨模块契约：`oryxos-core`。
- 默认端口：8080。
- 部署产物：Spring Boot Fat JAR。
- 代码缩进：2 个空格。
- Spring AI 只用于协议转换和 Tool Schema 生成。

仅在无法从仓库和 `CLAUDE.md` 推导时才向用户提问。

---

## 工作流

严格按照以下阶段执行：

```text
Discover → Plan → Apply → Verify → Report
```

每个阶段完成后立即执行对应验证；验证失败时停止后续阶段，报告真实失败原因，不宣称完成。

## Phase 0：Discover——扫描现状

开始修改前，读取：

- 根 `pom.xml`。
- 所有 `oryxos-*/pom.xml`。
- `.editorconfig`。
- `.pre-commit-config.yaml`。
- `.github/workflows/*.yml`。
- `oryxos-boot/src/main/resources/application*.yaml`。
- `oryxos-boot/src/main/resources/logback-spring.xml`。
- `oryxos-web/src/` 和 `oryxos-boot/src/`。
- 仓库中已有测试。

输出工程地基状态表：

| 状态 | 含义 |
| --- | --- |
| `FOUND` | 已存在且符合规范，禁止重复修改 |
| `PARTIAL` | 已存在但缺少关键配置或验证 |
| `MISSING` | 缺失，需要新增 |
| `CONFLICT` | 与 OryxOS Constitution 冲突，先报告再处理 |

必须检查：

- Java/Maven 版本约束。
- Maven 模块与依赖方向。
- Boot 和 CLI 可执行产物。
- 日志格式与 traceId 来源。
- Actuator、Prometheus、健康探针。
- Spring MVC 和 Virtual Thread。
- OpenAPI、错误格式、API 前缀。
- Spotless、Checkstyle、测试、SpotBugs。
- Dependency-Check、CodeQL、密钥扫描。
- CI、pre-commit、启动冒烟测试。

## Phase 1：Plan——生成增量计划

根据状态表生成计划：

- `FOUND`：保留并验证。
- `PARTIAL`：只补缺失部分。
- `MISSING`：新增最小实现。
- `CONFLICT`：说明影响和修复方式；除非修复方式明确且安全，否则先停下。

计划必须列出：

- 将修改或新增的文件。
- 每个阶段的验收命令。
- 是否影响已有 API、构建或部署行为。
- 安全扫描是否依赖外部网络或缓存。

不得把所有改动压成一个无法审查的大步骤。

---

## Phase 2：Maven 与 Java 工程基线

确认父 POM：

- `packaging=pom`。
- JDK 21 编译目标。
- Maven 3.9+ 和 Java 21 Enforcer 规则。
- 依赖版本集中在 `dependencyManagement`。
- 插件版本集中在 `pluginManagement` 或 properties。
- 所有插件版本显式锁定。
- `oryxos-boot` 聚合运行模块并生成 Fat JAR。
- `oryxos-cli` 生成可执行 CLI JAR。

OryxOS 默认模块：

```text
oryxos-core
oryxos-provider
oryxos-memory
oryxos-tool
oryxos-channel-cli
oryxos-storage
oryxos-web
oryxos-cli
oryxos-boot
```

如果模块已经存在，不重新创建。

### 验证

```bash
mvn --batch-mode -DskipTests validate
mvn --batch-mode -DskipTests package
```

---

## Phase 3：Java 格式与质量门禁

先建立质量门禁，再增加基础 Java 代码。

### 3.1 Spotless + google-java-format

父 POM 使用 Spotless：

- 固定 `spotless-maven-plugin` 版本。
- 固定 `google-java-format` 版本。
- 使用 `GOOGLE` 风格。
- 移除未使用 import。
- 清理尾随空白并保证文件末尾换行。
- `spotless:check` 绑定 `verify`。
- 本地修复使用 `mvn spotless:apply`。

不要同时配置会与 google-java-format 冲突的 import 或换行格式器。

### 3.2 Checkstyle

Checkstyle 只检查格式化器无法可靠处理的结构性规则，例如：

- 禁止通配符 import。
- Java 命名约定。
- 禁止 `System.out` / `System.err`。
- 修饰符顺序。
- 明确的模块级约束。

不要重复检查缩进、换行和水平对齐。

### 3.3 P3C / PMD

官方 Alibaba P3C-PMD 不作为 Java 21 默认阻断门禁。阿里 Java 开发手册可作为 Review 参考。

只有在满足以下条件时才接入 P3C 或 PMD：

1. 已验证版本兼容 JDK 21 和当前 PMD。
2. 规则不与 google-java-format / Checkstyle 重复。
3. 已有可审查的规则文件和抑制机制。
4. 用户明确要求启用。

### 验证

```bash
mvn spotless:apply
mvn spotless:check
mvn --batch-mode test
```

故意制造格式错误并确认 `spotless:check` 失败，然后恢复代码并重新验证。

---

## Phase 4：结构化日志与 HTTP Trace

检查或补齐 `oryxos-boot/src/main/resources/logback-spring.xml`：

- 非生产环境：可读 Console Pattern。
- `prod`：Logstash JSON 输出。
- 日志字段包含 `application`、`level`、`logger`、`thread`、`traceId`。
- 所有代码使用 SLF4J，禁止 `System.out`。
- 不记录 API Key、Token、密码、Cookie、Authorization Header 或完整敏感请求体。

在 `oryxos-web` 实现 HTTP trace 过滤器：

- 读取合法的 `X-Trace-Id`，否则生成新 ID。
- 校验传入 ID 的长度和字符范围。
- 将 traceId 放入 MDC。
- 将 traceId 写入响应头。
- 请求完成后必须在 `finally` 中清理 MDC。
- 不在 Filter 中吞掉业务异常。

添加测试验证：

- 自动生成 traceId。
- 传递合法 traceId。
- 拒绝或替换非法 traceId。
- 请求完成后 MDC 不泄漏。

---

## Phase 5：监控与健康检查

确认依赖：

- `spring-boot-starter-actuator`。
- `micrometer-registry-prometheus`。

确认配置：

- `/actuator/health`。
- `/actuator/health/liveness`。
- `/actuator/health/readiness`。
- `/actuator/prometheus`。
- `show-details: never` 或仅授权用户可见。
- Metrics 包含有限基数的 `application` 标签。

生产环境不得无保护暴露：

- `env`。
- `configprops`。
- `heapdump`。
- `threaddump`。
- `shutdown`。
- `httpexchanges`。
- 动态 `loggers`。

必要时使用 `application-prod.yaml` 收紧生产端点，不破坏本地开发体验。

指标标签禁止使用 userId、sessionId、traceId、完整 URL 等高基数值。

---

## Phase 6：HTTP Server 与 API 规范

确认：

```yaml
server:
  port: 8080
spring:
  threads:
    virtual:
      enabled: true
```

禁止引入 WebFlux/Reactor。

### OpenAPI

使用 Spring Boot 3 兼容的 `springdoc-openapi-starter-webmvc-ui`：

- OpenAPI JSON：`/v3/api-docs`。
- OpenAPI YAML：`/v3/api-docs.yaml`。
- Swagger UI：`/swagger-ui.html`。
- 仅扫描 OryxOS API 包和 `/api/**` 路径。
- 每个 Operation 使用稳定、唯一的 `operationId`。
- DTO 使用 Bean Validation 和 `@Schema` 描述约束。

### REST 约定

- API 前缀：`/api/v1`。
- URI 使用资源名词和复数形式。
- 使用真实 HTTP 状态码。
- 成功响应直接返回 DTO 或 `ResponseEntity<T>`。
- 分页等确有元数据需求时才使用 success envelope。

### 错误响应

使用 Spring 6 `ProblemDetail` 和 RFC 9457：

- 媒体类型：`application/problem+json`。
- 使用 `type`、`title`、`status`、`detail`、`instance`。
- 扩展字段至少包含稳定的 `errorCode` 和 `traceId`。
- `status` 必须与真实 HTTP 状态一致。
- `detail` 不暴露堆栈、SQL、密钥、内部路径或其他敏感信息。
- 使用 `@RestControllerAdvice` / `ResponseEntityExceptionHandler` 统一转换异常。
- 至少覆盖参数校验、400、404、409、500、503。

可以实现最小系统端点以验证 HTTP/OpenAPI 链路：

```text
GET /api/v1/health
GET /api/v1/info
```

不得在此阶段实现 Agent、Session、Memory 等业务 API。

---

## Phase 7：代码与依赖安全

安全检查分为快速门禁和深度扫描，避免本地开发被慢速网络扫描阻塞。

### 7.1 快速门禁：默认 `mvn verify`

接入：

- SpotBugs。
- Find Security Bugs。
- 单元测试和集成测试。

要求：

- 固定插件版本。
- 使用高价值、低误报规则作为阻断项。
- 不默认使用 `threshold=Low` 阻断全部低优先级告警。
- 误报只能通过带理由、可评审的 exclude filter 抑制。
- 报告作为 CI 构建产物保留。

### 7.2 深度依赖扫描：`security` Profile

接入 OWASP Dependency-Check：

- 放入 Maven `security` Profile。
- 使用明确的 `failBuildOnCVSS`，默认建议 8.0。
- 提供项目级 suppression 文件。
- 抑制项必须写明理由、漏洞编号和复查时间。
- CI 缓存 NVD 数据。
- 首次下载慢时不得误判为代码失败。

命令：

```bash
mvn --batch-mode -Psecurity verify
```

### 7.3 GitHub 安全工作流

新增或验证：

- CodeQL Java/Kotlin 扫描。
- Gitleaks 或等价 Secret Scan。
- Dependabot 或 Renovate 依赖更新。

不得把密钥扫描替换成简单的 `grep`。

---

## Phase 8：CI 与 pre-commit

### pre-commit

本地只运行快速检查：

```bash
mvn --batch-mode spotless:check test
```

不要在每次 commit 时运行 NVD 下载、完整 Dependency-Check 或耗时很长的端到端测试。

### CI

至少包含：

1. `verify`：JDK 21，运行 `mvn --batch-mode clean verify`。
2. `security`：运行 `mvn --batch-mode -Psecurity verify`，可按 PR、主分支或定时策略执行。
3. `codeql`：Java/Kotlin CodeQL。
4. `secret-scan`：扫描 Git 历史和 PR 变更中的凭证。
5. `smoke-test`：启动 Fat JAR 并验证基础端点。

CI 必须：

- 使用最小 `permissions`。
- 固定 Action 主版本；安全敏感 Action 优先固定 commit SHA。
- 启用 Maven 缓存。
- 任一强制检查失败时阻断合并。
- 上传测试、静态检查和安全报告。

---

## Phase 9：Verify——完整验收

### 构建验收

```bash
mvn spotless:check
mvn --batch-mode clean verify
mvn --batch-mode -Psecurity verify
```

### 产物验收

确认生成：

```text
oryxos-boot/target/oryxos-boot-<version>.jar
oryxos-cli/target/oryxos-cli-<version>-executable.jar
```

### 启动验收

启动 Fat JAR，等待应用 Ready，再检查：

```text
/actuator/health
/actuator/health/liveness
/actuator/health/readiness
/actuator/prometheus
/v3/api-docs
/swagger-ui.html
/api/v1/health
/api/v1/info
```

验收内容：

- Health 返回 `UP`。
- Prometheus 返回指标文本。
- OpenAPI JSON 可解析且包含稳定 operationId。
- Swagger UI 可加载。
- API 错误返回 `application/problem+json`。
- 响应带 `X-Trace-Id`。
- 进程能被正常终止，不遗留后台进程。

### 失败演示

在课程或明确要求的验证环境中，可以临时制造并随后恢复：

1. 格式错误，确认 Spotless 阻断。
2. 明显缺陷，确认 SpotBugs 阻断。
3. 假测试密钥，确认 Secret Scan 阻断。
4. 测试用高危旧依赖，确认 Dependency-Check 告警。

不得把故意引入的缺陷、密钥或漏洞依赖保留在工作树中。

---

## Report——最终报告

完成后输出：

### 1. 状态摘要

```text
FOUND    原有且验证通过
ADDED    本次新增
UPDATED  本次补齐
SKIPPED  本次不适用
FAILED   验证失败
```

### 2. 文件清单

列出所有新增和修改文件及其作用。

### 3. 验证结果

逐项报告：

- Spotless。
- Checkstyle（如启用）。
- Tests。
- SpotBugs / Find Security Bugs。
- Dependency-Check。
- CodeQL / Secret Scan 配置。
- Maven Build。
- Fat JAR。
- HTTP 端点。

### 4. 未完成项

明确区分：

- 因外部网络、权限或环境缺失而未执行。
- 需要用户决策。
- 属于后续业务 Feature，不在本 Skill 范围。

任何未执行的检查都必须明确写出，不能以“已配置”等同于“已验证”。

---

## Definition of Done

- [ ] 9 个 Maven 模块与依赖方向正确。
- [ ] JDK 21、Maven 3.9+ 约束生效。
- [ ] Boot Fat JAR 和 CLI 可执行 JAR 可生成。
- [ ] 开发日志可读，生产日志为 JSON。
- [ ] HTTP 请求具有 traceId，MDC 不泄漏。
- [ ] Actuator health、liveness、readiness、Prometheus 可访问。
- [ ] Virtual Thread 开启，未引入响应式栈。
- [ ] OpenAPI JSON 与 Swagger UI 可访问。
- [ ] API 使用 `/api/v1` 和真实 HTTP 状态码。
- [ ] 错误响应符合 RFC 9457，并包含 `errorCode`、`traceId`。
- [ ] Spotless 使用固定版本的 google-java-format。
- [ ] Checkstyle 不与格式化器重复冲突。
- [ ] 官方 P3C 不作为 Java 21 默认阻断门禁。
- [ ] SpotBugs + Find Security Bugs 接入默认验证。
- [ ] Dependency-Check 接入 `security` Profile。
- [ ] CodeQL、Secret Scan 和依赖更新机制存在。
- [ ] pre-commit 运行快速检查。
- [ ] CI 强制构建、测试、质量和安全门禁。
- [ ] `mvn clean verify` 全绿。
- [ ] 服务启动冒烟测试通过并正常停止。
- [ ] 所有敏感配置使用环境变量或 Secret 引用，无明文密钥。

## 与 Constitution / Spec-Kit 的分工

- **本 Skill**：检查、安装并验证工程地基。
- **Constitution / CLAUDE.md**：固定不可违背的架构与安全原则。
- **Maven / CI / pre-commit**：机器强制执行质量门禁。
- **Spec-Kit Feature**：在地基完成后开发 Provider、ReAct、Memory、Tool、Web Service 等业务能力。

本 Skill 是 OryxOS 项目专用入口；内部采用通用标准工具。只有在多个独立项目中验证稳定后，才考虑把其中的通用流程抽取成独立的 Java 工程初始化 Skill。
