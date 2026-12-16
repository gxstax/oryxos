# Quick Start

## Requirements

- JDK 21 or newer
- Maven 3.9 or newer

## Build the Java project

From the repository root:

```bash
mvn clean package
```

The build produces the Spring Boot application at:

```text
oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar
```

## Run the engineering skeleton

```bash
java -jar oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar
```

Tomcat starts on port `8080`. Business controllers are not implemented yet, so the root path currently returns `404 Not Found`. The Actuator health endpoint is available:

```bash
curl http://localhost:8080/actuator/health
```

## Print the CLI version

```bash
java -jar oryxos-cli/target/oryxos-cli-0.1.0-SNAPSHOT-executable.jar --version
```

Expected output:

```text
OryxOS 0.1.0-SNAPSHOT
```

## Current limitation

Database auto-configuration is temporarily disabled until SQLite persistence is implemented. This build validates the module boundaries, packaging and entry points; it is not a usable Agent OS release yet.
