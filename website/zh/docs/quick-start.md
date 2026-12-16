# 快速开始

## 环境要求

- JDK 21 或更高版本
- Maven 3.9 或更高版本

## 构建 Java 工程

在仓库根目录执行：

```bash
mvn clean package
```

Spring Boot 应用产物位于：

```text
oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar
```

## 运行工程骨架

```bash
java -jar oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar
```

Tomcat 会监听 `8080` 端口。业务 Controller 尚未实现，因此根路径当前返回 `404 Not Found`。Actuator 健康端点已经可用：

```bash
curl http://localhost:8080/actuator/health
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

SQLite 持久化实现完成前，数据库自动配置暂时关闭。当前版本只验证模块边界、打包和入口，不是可用的 Agent OS 发布版本。
