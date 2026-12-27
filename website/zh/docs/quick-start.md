# 快速开始

## 环境要求

- JDK 21
- Maven 3.9 或更高版本
- 用于运行冒烟测试的 `curl`

先确认 Maven 正在使用 JDK 21：

```bash
mvn -version
```

## 验证工程地基

在仓库根目录执行：

```bash
mvn clean verify
```

该命令会执行测试、Google Java Format、Checkstyle、SpotBugs 和 Find Security Bugs。

深度依赖漏洞扫描位于安全 Profile。首次运行需要下载漏洞数据，耗时可能较长：

```bash
mvn -Psecurity verify
```

## 构建 Java 工程

```bash
mvn clean package
```

构建产物包括：

```text
oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar
oryxos-cli/target/oryxos-cli-0.1.0-SNAPSHOT-executable.jar
```

## 运行工程地基

```bash
java -jar oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar
```

Tomcat 会监听 `8080` 端口。当前可用的工程地基端点包括：

```bash
curl http://localhost:8080/api/v1/health
curl http://localhost:8080/api/v1/info
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/prometheus
```

OpenAPI 位于 `/v3/api-docs`，Swagger UI 位于 `/swagger-ui.html`。

可以运行完整的启动与端点冒烟测试：

```bash
scripts/smoke-test.sh
```

## 查看 CLI 版本

```bash
java -jar oryxos-cli/target/oryxos-cli-0.1.0-SNAPSHOT-executable.jar --version
```

预期输出：

```text
OryxOS 0.1.0-SNAPSHOT
```

## 当前限制

SQLite 持久化完成前，数据库自动配置暂时关闭。Provider、ReAct、Memory 与 Tool 等运行时能力仍在实现中；当前版本不是生产可用的 Agent OS 发布版本。
