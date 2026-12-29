package io.oryxos.core.provider;

/** Persists one LLM call audit event synchronously. */
@FunctionalInterface
public interface LlmCallAuditRecorder {

  void record(LlmCallAuditEntry entry);
}
