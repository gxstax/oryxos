# Quick Start

## Requirements

- JDK 21
- Maven 3.9 or newer
- `curl` for the runtime smoke test

Ensure Maven is running on JDK 21:

```bash
mvn -version
```

## Verify the engineering foundation

From the repository root:

```bash
mvn clean verify
```

This runs tests, Google Java Format checks, Checkstyle, SpotBugs and Find Security Bugs.

The deeper dependency vulnerability scan is available through the security profile. It downloads vulnerability data and can be slow on its first run:

```bash
mvn -Psecurity verify
```

## Build the Java project

```bash
mvn clean package
```

The build produces:

```text
oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar
oryxos-cli/target/oryxos-cli-0.1.0-SNAPSHOT-executable.jar
```

## Run the engineering foundation

```bash
java -jar oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar
```

Tomcat starts on port `8080`. Available foundation endpoints include:

```bash
curl http://localhost:8080/api/v1/health
curl http://localhost:8080/api/v1/info
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/prometheus
```

OpenAPI is available at `/v3/api-docs`, and Swagger UI at `/swagger-ui.html`.

Run the complete startup and endpoint check with:

```bash
scripts/smoke-test.sh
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

Database auto-configuration is temporarily disabled until SQLite persistence is implemented. The Provider, ReAct, Memory and Tool runtime capabilities remain under implementation; this is not a production-ready Agent OS release.
