# Development Status

OryxOS is currently in the **Pre-Alpha engineering skeleton** stage.

## Completed

- Product positioning and industry research
- Demand analysis and technical design
- Nine-module Maven reactor
- Java 21 compilation and Spring Boot packaging
- Runnable Boot and CLI entry points
- Structured development logs and production JSON logs
- HTTP trace propagation with `X-Trace-Id`
- Actuator health probes, metrics and Prometheus endpoint
- `/api/v1` system endpoints, OpenAPI and RFC 9457 errors
- Google Java Format, Checkstyle, SpotBugs and security workflows
- Initial bilingual project website

## Roadmap

The philosophy is **slow is fast: be deliberate and stay focused.** Nail the single-node runtime kernel first, then grow distributed capabilities on top.

- **Stage one (current): single-node runtime kernel** — five core capabilities, config-as-agent, multi-agent coexistence, REST API and MCP.
- **Stage two (planned): distributed foundation** — stateless nodes, externalized state, multi-replica deployment.
- **Stage three (vision): cross-node agent collaboration** — A2A, cross-node discovery, delegation and reliable async collaboration.
- **Horizontal (across stages)** — multi-tenancy, SSO, full audit, tool policy, observability and web admin.

## Next

1. Provider abstraction and explicit model mapping
2. OryxOS-managed ReAct loop
3. Memory and Tool subsystems
4. SQLite persistence and audit records
5. REST API and scheduler
6. End-to-end acceptance scenarios

## Not production ready

Authentication, multi-tenancy, strong sandbox isolation, complete audit querying, enterprise IM channels and high availability belong to later stages. The current whitelist sandbox design must not be presented as process isolation.

## License

Apache License 2.0.
