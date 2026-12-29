package io.oryxos.core.provider;

import java.time.Instant;
import java.util.Objects;

/** Immutable audit event for one attempted LLM provider call. */
public record LlmCallAuditEntry(
    String sessionId,
    String provider,
    String model,
    Integer promptTokens,
    Integer completionTokens,
    Integer totalTokens,
    boolean success,
    String errorMessage,
    String traceId,
    long durationMs,
    Instant createdAt) {

  public LlmCallAuditEntry {
    sessionId = requireText(sessionId, "sessionId");
    provider = requireText(provider, "provider");
    model = requireText(model, "model");
    requireNonNegative(promptTokens, "promptTokens");
    requireNonNegative(completionTokens, "completionTokens");
    requireNonNegative(totalTokens, "totalTokens");
    if (durationMs < 0) {
      throw new IllegalArgumentException("durationMs must not be negative");
    }
    if (success && errorMessage != null) {
      throw new IllegalArgumentException("successful calls must not have an errorMessage");
    }
    if (!success) {
      errorMessage = requireText(errorMessage, "errorMessage");
    }
    if (traceId != null) {
      traceId = requireText(traceId, "traceId");
      if (traceId.length() > 64) {
        throw new IllegalArgumentException("traceId must not exceed 64 characters");
      }
    }
    createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
  }

  private static String requireText(String value, String fieldName) {
    Objects.requireNonNull(value, fieldName + " must not be null");
    String normalized = value.trim();
    if (normalized.isEmpty()) {
      throw new IllegalArgumentException(fieldName + " must not be blank");
    }
    return normalized;
  }

  private static void requireNonNegative(Integer value, String fieldName) {
    if (value != null && value < 0) {
      throw new IllegalArgumentException(fieldName + " must not be negative");
    }
  }
}
