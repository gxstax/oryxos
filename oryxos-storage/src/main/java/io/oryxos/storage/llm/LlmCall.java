package io.oryxos.storage.llm;

import io.oryxos.core.provider.LlmCallAuditEntry;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Persistent LLM provider call audit row. */
@Entity
@Table(name = "llm_calls")
public class LlmCall {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "session_id", nullable = false)
  private String sessionId;

  @Column(nullable = false)
  private String provider;

  @Column(nullable = false)
  private String model;

  @Column(name = "prompt_tokens")
  private Integer promptTokens;

  @Column(name = "completion_tokens")
  private Integer completionTokens;

  @Column(name = "total_tokens")
  private Integer totalTokens;

  @Column(nullable = false)
  private boolean success;

  @Column(name = "error_message")
  private String errorMessage;

  @Column(name = "trace_id", length = 64)
  private String traceId;

  @Column(name = "duration_ms", nullable = false)
  private long durationMs;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected LlmCall() {}

  private LlmCall(LlmCallAuditEntry entry) {
    sessionId = entry.sessionId();
    provider = entry.provider();
    model = entry.model();
    promptTokens = entry.promptTokens();
    completionTokens = entry.completionTokens();
    totalTokens = entry.totalTokens();
    success = entry.success();
    errorMessage = entry.errorMessage();
    traceId = entry.traceId();
    durationMs = entry.durationMs();
    createdAt = entry.createdAt();
  }

  static LlmCall from(LlmCallAuditEntry entry) {
    return new LlmCall(entry);
  }

  public Long getId() {
    return id;
  }

  public String getSessionId() {
    return sessionId;
  }

  public String getProvider() {
    return provider;
  }

  public String getModel() {
    return model;
  }

  public Integer getPromptTokens() {
    return promptTokens;
  }

  public Integer getCompletionTokens() {
    return completionTokens;
  }

  public Integer getTotalTokens() {
    return totalTokens;
  }

  public boolean isSuccess() {
    return success;
  }

  public String getErrorMessage() {
    return errorMessage;
  }

  public String getTraceId() {
    return traceId;
  }

  public long getDurationMs() {
    return durationMs;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
