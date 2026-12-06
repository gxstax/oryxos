# Feature Specification: Provider 与 ReAct CLI 对话

**Feature Branch**: Not created (no `before_specify` hook configured)

**Created**: 2026-12-06

**Status**: Draft

**Input**: User description: "Provider抽象 + ReAct Loog：让 oryxos chat 能进行多轮对话，LLM 可决定调用工具（如查天气），OryxOS 执行后回填结果继续推理，直到给出最终回答。"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - 使用指定 Provider 进行多轮对话 (Priority: P1)

作为本地使用 OryxOS 的业务开发者，我希望通过 `oryxos chat` 启动一个 Agent 对话，并由该
Agent 配置中指定的 Provider 生成回答，使我能够连续交流且后续问题可以引用本次会话的早期
内容。

**Why this priority**: Provider 选择和多轮上下文是所有后续 ReAct 与 Tool 能力的前提；即使
暂不调用 Tool，该故事也能独立交付一个可使用的对话 MVP。

**Independent Test**: 准备两个名称不同的可用 Provider，并让 Agent 选择其中一个；启动对话，
完成至少 10 轮包含前文引用的交流，验证每次调用都使用所选 Provider，且后续回答能正确使用
早期对话中给出的事实。

**Acceptance Scenarios**:

1. **Given** Agent 引用了一个已配置且可用的 Provider，**When** 用户启动 `oryxos chat` 并发送
   第一条消息，**Then** 系统使用该 Provider 返回回答并保留本轮消息。
2. **Given** 用户已经在当前对话中提供了一个事实，**When** 用户在后续轮次询问该事实，
   **Then** 最终回答与当前会话中已提供的内容一致。
3. **Given** 系统同时配置了多个 Provider，且 Agent 选择其中一个，**When** 用户发送消息，
   **Then** 只有被选择的 Provider 收到本轮请求，其他 Provider 不被调用。
4. **Given** Agent 引用了不存在的 Provider 名称，**When** 用户启动或发送消息，**Then** 系统
   返回包含无效名称的明确错误，且不会静默选择其他 Provider。

---

### User Story 2 - 通过 Tool 完成 ReAct 推理 (Priority: P2)

作为正在对话的用户，我希望 Agent 能根据问题自主决定是否调用已授权 Tool，并在获得 Tool
结果后继续推理，从而得到基于真实外部信息的最终回答，而不是只得到一次模型回复。

**Why this priority**: Tool 调用是 Agent 区别于普通聊天机器人的核心价值，但它依赖 P1 已经
能够稳定调用 Provider 并维护对话上下文。

**Independent Test**: 为 Agent 提供一个可预测的天气查询 Tool，询问指定城市天气；验证模型
提出 Tool 请求、OryxOS 恰好执行一次、结果按顺序回填、模型继续推理并给出包含天气信息的
最终回答。

**Acceptance Scenarios**:

1. **Given** Agent 可使用天气查询 Tool，**When** 用户询问需要实时天气才能回答的问题，
   **Then** 模型可以请求该 Tool，系统执行一次并把结果作为新观察继续推理，最终回答包含
   Tool 返回的天气事实。
2. **Given** 用户问题不需要任何 Tool，**When** 模型直接给出最终回答，**Then** 系统不执行
   Tool，并将该回答直接返回用户。
3. **Given** 模型在一轮中请求多个可用 Tool，**When** 系统处理这些请求，**Then** Tool 按模型
   返回的顺序逐个执行，每个请求恰好执行一次，结果也按相同顺序进入后续推理。
4. **Given** Tool 成功返回结果但模型还需要继续处理，**When** 下一轮推理开始，**Then** 新请求
   同时包含原始问题、已有对话和对应 ToolResult，直至产生最终回答。

---

### User Story 3 - 可预测地处理失败和循环终止 (Priority: P3)

作为使用 Agent 的开发者，我希望 Provider、Tool 或推理循环出现异常时得到明确且可追踪的
结果，并确保系统不会无限调用模型或工具，从而可以安全地调试和运行 Agent。

**Why this priority**: 失败保护不增加新的业务能力，但它决定了 Agent 是否可控、可诊断，且能
防止错误配置或模型行为导致无限循环和重复副作用。

**Independent Test**: 分别模拟 Provider 失败、未知 Tool、Tool 拒绝、Tool 执行失败以及模型在
每轮都请求 Tool 的场景，验证没有隐式 Provider fallback、每个 Tool 请求最多执行一次、失败
进入后续观察或明确返回，并在第 10 次迭代后终止。

**Acceptance Scenarios**:

1. **Given** 被选择的 Provider 调用失败，**When** 系统等待模型回答，**Then** 当前请求以明确
   错误结束，不调用其他 Provider，已存在的会话消息保持可诊断状态。
2. **Given** 模型请求一个未授权或不存在的 Tool，**When** 系统处理该请求，**Then** 实际操作
   不会发生，失败信息作为 ToolResult 进入受控处理路径并可被追踪。
3. **Given** Tool 执行失败，**When** 结果返回循环，**Then** 失败结果与原 Tool 请求保持关联，
   模型可以基于该结果给出最终说明，但系统不会自动重复执行同一请求。
4. **Given** 模型持续请求 Tool 且始终不产生最终回答，**When** 达到 Agent 配置的最大迭代次数，
   **Then** 循环立即终止并向用户返回达到上限的明确结果。

### Edge Cases

- 用户提交空白消息时，系统拒绝该输入并保持当前会话可继续使用，不调用 Provider。
- Provider 名称为空、重复或大小写不一致时，系统按配置定义进行确定性校验，不进行模糊猜测。
- Provider 返回空回答或既无最终文本也无 Tool 请求时，系统将其视为无效响应并明确结束本轮。
- Tool 请求缺少必填参数或参数类型不正确时，系统在实际执行前拒绝请求并生成失败 ToolResult。
- Tool 返回空内容、超时、超大结果或敏感错误信息时，系统保留成功/失败语义，同时向模型和
  用户暴露受控内容。
- 同一模型响应包含多个 Tool 请求时，系统顺序执行；后一个请求不得早于前一个请求完成。
- 用户在 ReAct 循环执行期间请求退出时，当前处理必须结束或被安全取消，不得遗留后台 Tool
  执行。
- 对话历史超过配置上限时，系统保留 Agent 指令和最近对话；裁剪行为不得打乱剩余消息顺序。

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: 系统 MUST 允许用户通过 `oryxos chat` 选择一个已定义的 Agent 并开始交互式对话。
- **FR-002**: 系统 MUST 根据 Agent 配置中的唯一 Provider 名称选择确定的 Provider；选择过程
  MUST 不依赖模糊匹配或隐式默认替代。
- **FR-003**: 系统 MUST 在对话开始或首次调用前验证 Provider 是否存在且配置完整；验证失败时
  MUST 返回可定位到 Provider 名称的错误。
- **FR-004**: 系统 MUST 在当前 CLI 对话期间维护有序消息历史，包括用户消息、模型消息、Tool
  请求和 ToolResult。
- **FR-005**: 每次模型调用 MUST 获得当前 Agent 指令、受历史上限约束的会话消息和该 Agent
  当前可用 Tool 的描述。
- **FR-006**: 系统 MUST 区分模型的最终回答与 Tool 请求；最终回答 MUST 结束当前用户消息的
  ReAct 循环，Tool 请求 MUST 进入受控 Tool 执行流程。
- **FR-007**: 每个模型产生的 Tool 请求 MUST 在参数和授权校验通过后恰好执行一次；任何框架、
  Provider 或适配层 MUST NOT 自动执行该请求。
- **FR-008**: 同一模型响应包含多个 Tool 请求时，系统 MUST 按响应中的顺序逐个处理，MUST NOT
  并行执行。
- **FR-009**: 每个 ToolResult MUST 与原 Tool 请求关联，并按执行顺序追加到当前会话后再发起
  下一次模型调用。
- **FR-010**: 系统 MUST 重复“组装上下文、调用 Provider、处理 Tool 请求、回填 ToolResult”
  的过程，直到模型给出最终回答或达到终止条件。
- **FR-011**: ReAct 循环 MUST 具有可按 Agent 配置的最大迭代次数，默认值 MUST 为 10；达到
  上限后 MUST 不再调用 Provider 或 Tool。
- **FR-012**: Provider 失败时系统 MUST 直接返回明确错误，MUST NOT 在本 Feature 中执行
  fallback、hedge racing 或 circuit-breaker 切换。
- **FR-013**: Tool 不存在、未授权、参数无效、被安全策略拒绝或执行失败时，系统 MUST 阻止
  未获批准的实际操作，并产生可关联、可观察的失败结果。
- **FR-014**: 每次模型调用和 Tool 调用 MUST 可按会话、用户轮次和迭代次序追踪，并记录选择的
  Provider 或 Tool、成功状态、错误和耗时；密钥 MUST NOT 出现在记录中。
- **FR-015**: 系统 MUST 保证在错误、达到迭代上限或用户退出后，不存在仍由该轮对话触发的
  未受控后台 Tool 执行。
- **FR-016**: CLI MUST 清楚区分最终回答、配置错误、Provider 错误、Tool 错误和迭代上限结果，
  使用户无需查看内部堆栈即可判断本轮结果。
- **FR-017**: 用户 MUST 能通过明确的退出指令结束对话；正常退出 MUST 保持终端处于可预期状态。

### Scope Boundaries

**Included**:

- CLI 交互入口的一次活动会话和多轮上下文。
- 按 Agent 配置名称选择 Provider。
- 最终回答、单个或多个顺序 Tool 请求、ToolResult 回填和循环终止。
- Provider 与 Tool 失败的用户可见结果及调用追踪。
- 一个可重复验证的天气查询类 Tool 场景。

**Excluded**:

- REST API、Scheduler 和企业 IM Channel 入口。
- Provider fallback、hedge racing、circuit breaker 和自动重试编排。
- Tool 并行执行、流式输出、Agent 间委托和可视化工作流。
- 跨进程重启恢复 CLI 对话、长期 Memory、自动记忆提取和语义检索。
- 完整认证、RBAC、多租户和容器或 MicroVM 级隔离。

### Key Entities *(include if feature involves data)*

- **Agent Runtime Profile**: 一次对话所使用的 Agent 运行配置，包含 Agent 标识、Provider 名称、
  可用 Tool 集合、最大迭代次数和历史上限。
- **Provider**: 可被唯一名称引用的模型服务，负责接收对话上下文并返回最终回答或 Tool 请求。
- **Chat Session**: 当前 `oryxos chat` 进程中的对话容器，关联一个 Agent 并保存有序消息历史。
- **Message**: 会话中的有序记录，表示用户输入、模型输出或 ToolResult，并带有所属轮次和角色。
- **Model Call**: 一次对 Provider 的请求及其结果，关联会话、迭代序号、Provider、结果状态、
  用量和耗时。
- **Tool Request**: 模型提出的执行意图，包含调用标识、Tool 名称和输入参数。
- **ToolResult**: Tool 请求的受控结果，包含调用标识、成功状态、内容、错误和可重试提示。
- **Final Response**: 当前用户消息对应的终态回答，结束本轮 ReAct 循环并返回 CLI 用户。

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 在包含至少两个 Provider 的验收矩阵中，100% 的对话调用命中 Agent 指定的
  Provider；无效名称 100% 返回明确错误且不会调用其他 Provider。
- **SC-002**: 用户可连续完成至少 10 轮对话，所有要求引用前文的验收问题均能从仍在历史范围内
  的早期消息获得正确上下文，消息顺序准确率为 100%。
- **SC-003**: 在所有 Tool 辅助验收场景中，每个 Tool 请求恰好执行一次，ToolResult 100% 与
  原请求正确关联，最终回答包含完成任务所需的 Tool 事实。
- **SC-004**: 对包含多个 Tool 请求的验收场景，100% 按模型给出的顺序完成，且不存在并行或
  重复执行。
- **SC-005**: 对持续请求 Tool 的模型行为，100% 的运行都在配置的最大迭代次数内终止；达到
  默认上限时 Provider 和 Tool 的调用次数不会超过 10 轮允许的数量。
- **SC-006**: Provider 失败、未知 Tool、无效参数、安全拒绝和 Tool 失败场景 100% 返回可区分
  的结果，不出现静默 fallback、未授权副作用或遗留后台执行。
- **SC-007**: 100% 的模型调用和 Tool 调用可从会话与迭代顺序追踪到结果，且抽查记录中不包含
  密钥。
- **SC-008**: 在 Provider 和 Tool 正常响应的前提下，至少 90% 的首次使用者能在 3 分钟内完成
  “启动对话、询问天气、获得基于 ToolResult 的最终回答”验收流程。
- **SC-009**: 除外部 Provider 或 Tool 自身等待时间外，95% 的输入在 1 秒内呈现正在处理、结果
  或明确错误反馈，用户不会误以为命令无响应。

## Assumptions

- 用户描述中的 “ReAct Loog” 按 “ReAct Loop” 理解。
- Agent 定义、Provider 凭证和至少一个验收用 Tool 已由管理员正确配置；本 Feature 不负责创建
  或管理这些配置。
- 多轮对话只保证当前 `oryxos chat` 进程内连续有效；跨重启恢复由后续 Session 持久化范围完成。
- 默认最大 ReAct 迭代次数为 10，默认保留最近 20 轮对话；Agent 可在允许范围内覆盖。
- 核心执行采用同步、顺序语义；本 Feature 不提供流式输出和并行 Tool 调用。
- 天气查询是验收示例，不把某一家天气服务规定为产品依赖。
- 核心阶段 Provider 失败直接返回，不自动切换备用 Provider。
- CLI 面向本机可信用户，认证、租户隔离和企业 IM 接入不属于本 Feature。
- Provider 可位于本地或云端；使用云端 Provider 时，Prompt 和 ToolResult 会离开本机，部署方
  负责确认外发策略。
