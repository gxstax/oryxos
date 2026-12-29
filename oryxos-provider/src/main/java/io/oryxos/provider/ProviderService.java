package io.oryxos.provider;

import io.oryxos.core.profile.Profile;
import io.oryxos.core.provider.LlmCallAuditEntry;
import io.oryxos.core.provider.LlmCallAuditRecorder;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import org.slf4j.MDC;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;

/** Performs one explicitly routed, synchronous LLM provider call. */
public final class ProviderService {

  private static final int MAX_ERROR_LENGTH = 512;
  private static final int MAX_ERROR_SCAN_LENGTH = 2048;
  private static final List<String> SENSITIVE_LABELS =
      List.of("authorization", "api_key", "api-key", "apikey", "token", "secret", "response body");

  private final Map<String, ChatModel> providerModels;
  private final LlmCallAuditRecorder auditRecorder;

  public ProviderService(
      Map<String, ChatModel> providerModels, LlmCallAuditRecorder auditRecorder) {
    Objects.requireNonNull(providerModels, "providerModels must not be null");
    this.providerModels = Map.copyOf(providerModels);
    this.auditRecorder = Objects.requireNonNull(auditRecorder, "auditRecorder must not be null");
  }

  public ChatResponse chat(String sessionId, Profile profile, Prompt prompt) {
    requireText(sessionId, "sessionId");
    Objects.requireNonNull(profile, "profile must not be null");
    Objects.requireNonNull(prompt, "prompt must not be null");
    String providerName = profile.provider().name();
    ChatModel model = providerModels.get(providerName);
    if (model == null) {
      throw new ProviderNotFoundException(providerName);
    }

    Prompt request = request(profile, prompt);
    long startedAt = System.nanoTime();
    ChatResponse response;
    try {
      response = model.call(request);
    } catch (RuntimeException providerFailure) {
      LlmCallAuditEntry failureEntry =
          failureEntry(sessionId, profile, providerFailure, elapsedMillis(startedAt));
      try {
        auditRecorder.record(failureEntry);
      } catch (RuntimeException auditFailure) {
        auditFailure.addSuppressed(providerFailure);
        throw auditFailure;
      }
      throw providerFailure;
    }
    auditRecorder.record(successEntry(sessionId, profile, response, elapsedMillis(startedAt)));
    return response;
  }

  private static Prompt request(Profile profile, Prompt prompt) {
    ChatOptions incomingOptions = prompt.getOptions();
    ToolCallingChatOptions.Builder builder =
        ToolCallingChatOptions.builder()
            .model(profile.provider().model())
            .temperature(profile.provider().temperature())
            .internalToolExecutionEnabled(false);
    copyCommonOptions(incomingOptions, builder);
    if (incomingOptions instanceof ToolCallingChatOptions toolOptions) {
      builder
          .toolCallbacks(toolOptions.getToolCallbacks())
          .toolNames(toolOptions.getToolNames())
          .toolContext(toolOptions.getToolContext());
    }
    return new Prompt(prompt.getInstructions(), builder.build());
  }

  private static void copyCommonOptions(ChatOptions source, ToolCallingChatOptions.Builder target) {
    if (source == null) {
      return;
    }
    if (source.getFrequencyPenalty() != null) {
      target.frequencyPenalty(source.getFrequencyPenalty());
    }
    if (source.getMaxTokens() != null) {
      target.maxTokens(source.getMaxTokens());
    }
    if (source.getPresencePenalty() != null) {
      target.presencePenalty(source.getPresencePenalty());
    }
    if (source.getStopSequences() != null) {
      target.stopSequences(source.getStopSequences());
    }
    if (source.getTopK() != null) {
      target.topK(source.getTopK());
    }
    if (source.getTopP() != null) {
      target.topP(source.getTopP());
    }
  }

  private static LlmCallAuditEntry successEntry(
      String sessionId, Profile profile, ChatResponse response, long durationMs) {
    Usage usage = usage(response);
    return new LlmCallAuditEntry(
        sessionId,
        profile.provider().name(),
        profile.provider().model(),
        usage == null ? null : usage.getPromptTokens(),
        usage == null ? null : usage.getCompletionTokens(),
        usage == null ? null : usage.getTotalTokens(),
        true,
        null,
        MDC.get("traceId"),
        durationMs,
        Instant.now());
  }

  private static LlmCallAuditEntry failureEntry(
      String sessionId, Profile profile, RuntimeException failure, long durationMs) {
    return new LlmCallAuditEntry(
        sessionId,
        profile.provider().name(),
        profile.provider().model(),
        null,
        null,
        null,
        false,
        sanitize(failure),
        MDC.get("traceId"),
        durationMs,
        Instant.now());
  }

  private static Usage usage(ChatResponse response) {
    return response.getMetadata().getUsage();
  }

  private static String sanitize(RuntimeException failure) {
    String message = failure.getMessage();
    if (message == null || message.isBlank()) {
      message = failure.getClass().getSimpleName();
    }
    String sanitized =
        message.length() <= MAX_ERROR_SCAN_LENGTH
            ? message
            : message.substring(0, MAX_ERROR_SCAN_LENGTH);
    for (String label : SENSITIVE_LABELS) {
      sanitized = redactValue(sanitized, label);
    }
    return sanitized.length() <= MAX_ERROR_LENGTH
        ? sanitized
        : sanitized.substring(0, MAX_ERROR_LENGTH);
  }

  private static String redactValue(String text, String label) {
    String result = text;
    int searchFrom = 0;
    while (searchFrom < result.length()) {
      String lowerCase = result.toLowerCase(Locale.ROOT);
      int labelStart = lowerCase.indexOf(label, searchFrom);
      if (labelStart < 0) {
        return result;
      }
      int separator = labelStart + label.length();
      while (separator < result.length() && Character.isWhitespace(result.charAt(separator))) {
        separator++;
      }
      if (separator >= result.length()
          || (result.charAt(separator) != ':' && result.charAt(separator) != '=')) {
        searchFrom = labelStart + label.length();
        continue;
      }
      int valueStart = separator + 1;
      while (valueStart < result.length() && Character.isWhitespace(result.charAt(valueStart))) {
        valueStart++;
      }
      int valueEnd = valueStart;
      while (valueEnd < result.length() && !isValueDelimiter(result.charAt(valueEnd))) {
        valueEnd++;
      }
      result = result.substring(0, valueStart) + "[REDACTED]" + result.substring(valueEnd);
      searchFrom = valueStart + "[REDACTED]".length();
    }
    return result;
  }

  private static boolean isValueDelimiter(char character) {
    return character == ',' || character == ';' || character == '\n' || character == '\r';
  }

  private static long elapsedMillis(long startedAt) {
    return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
  }

  private static void requireText(String value, String fieldName) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(fieldName + " must not be blank");
    }
  }
}
