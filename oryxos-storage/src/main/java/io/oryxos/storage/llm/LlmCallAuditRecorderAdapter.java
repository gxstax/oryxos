package io.oryxos.storage.llm;

import io.oryxos.core.provider.LlmCallAuditEntry;
import io.oryxos.core.provider.LlmCallAuditRecorder;
import java.util.Objects;
import org.springframework.stereotype.Component;

/** JPA-backed implementation of the core LLM audit contract. */
@Component
public final class LlmCallAuditRecorderAdapter implements LlmCallAuditRecorder {

  private final LlmCallRepository repository;

  public LlmCallAuditRecorderAdapter(LlmCallRepository repository) {
    this.repository = Objects.requireNonNull(repository, "repository must not be null");
  }

  @Override
  public void record(LlmCallAuditEntry entry) {
    repository.saveAndFlush(LlmCall.from(Objects.requireNonNull(entry, "entry must not be null")));
  }
}
