package io.oryxos.storage.llm;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data access to durable LLM call audit rows. */
public interface LlmCallRepository extends JpaRepository<LlmCall, Long> {}
