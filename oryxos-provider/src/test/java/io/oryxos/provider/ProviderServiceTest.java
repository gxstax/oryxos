package io.oryxos.provider;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.oryxos.core.profile.Profile;
import io.oryxos.core.provider.LlmCallAuditEntry;
import io.oryxos.core.provider.LlmCallAuditRecorder;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.MDC;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.AssistantMessage.ToolCall;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.metadata.DefaultUsage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.DefaultToolDefinition;

class ProviderServiceTest {

  @Test
  @SuppressWarnings("checkstyle:MethodName")
  void 按名路由_两个provider不串台() {
    ChatModel deepseek = mock(ChatModel.class);
    ChatModel qwen = mock(ChatModel.class);
    LlmCallAuditRecorder auditRecorder = mock(LlmCallAuditRecorder.class);
    ChatResponse response = response("hello");
    when(qwen.call(any(Prompt.class))).thenReturn(response);
    ProviderService service =
        new ProviderService(Map.of("deepseek", deepseek, "qwen", qwen), auditRecorder);

    ChatResponse actual = service.chat("s-1", profileUsing("qwen"), new Prompt("hi"));

    assertEquals(response, actual);
    verify(qwen, times(1)).call(any(Prompt.class));
    verify(deepseek, never()).call(any(Prompt.class));
  }

  @Test
  void unknownProviderFailsBeforeAnyModelCall() {
    ChatModel deepseek = mock(ChatModel.class);
    ChatModel qwen = mock(ChatModel.class);
    ProviderService service =
        new ProviderService(
            Map.of("deepseek", deepseek, "qwen", qwen), mock(LlmCallAuditRecorder.class));

    ProviderNotFoundException exception =
        assertThrows(
            ProviderNotFoundException.class,
            () -> service.chat("s-1", profileUsing("missing"), new Prompt("hi")));

    assertEquals("Provider not found: missing", exception.getMessage());
    verify(deepseek, never()).call(any(Prompt.class));
    verify(qwen, never()).call(any(Prompt.class));
  }

  @Test
  @SuppressWarnings("checkstyle:MethodName")
  void 带工具schema调用_请求里关闭了自动执行() {
    ChatModel qwen = mock(ChatModel.class);
    LlmCallAuditRecorder auditRecorder = mock(LlmCallAuditRecorder.class);
    ToolCallback callback =
        new ToolCallback() {
          @Override
          public org.springframework.ai.tool.definition.ToolDefinition getToolDefinition() {
            return new DefaultToolDefinition("search", "Search", "{\"type\":\"object\"}");
          }

          @Override
          public String call(String toolInput) {
            throw new AssertionError("Provider layer must not execute tools");
          }
        };
    ToolCallingChatOptions incomingOptions =
        ToolCallingChatOptions.builder()
            .toolCallbacks(callback)
            .internalToolExecutionEnabled(true)
            .build();
    Prompt incoming = new Prompt("find documents", incomingOptions);
    AssistantMessage assistantMessage =
        AssistantMessage.builder()
            .content("")
            .toolCalls(List.of(new ToolCall("call-1", "function", "search", "{}")))
            .build();
    ChatResponse response = new ChatResponse(List.of(new Generation(assistantMessage)));
    when(qwen.call(any(Prompt.class))).thenReturn(response);
    ProviderService service = new ProviderService(Map.of("qwen", qwen), auditRecorder);

    ChatResponse actual = service.chat("s-1", profileUsing("qwen"), incoming);

    ArgumentCaptor<Prompt> captor = ArgumentCaptor.forClass(Prompt.class);
    verify(qwen).call(captor.capture());
    ToolCallingChatOptions sentOptions = (ToolCallingChatOptions) captor.getValue().getOptions();
    assertFalse(sentOptions.getInternalToolExecutionEnabled());
    assertEquals(List.of(callback), sentOptions.getToolCallbacks());
    assertTrue(actual.hasToolCalls());
    assertEquals(response, actual);
  }

  @Test
  void successRecordsUsageAndTraceExactlyOnce() {
    ChatModel qwen = mock(ChatModel.class);
    LlmCallAuditRecorder auditRecorder = mock(LlmCallAuditRecorder.class);
    ChatResponse response =
        new ChatResponse(
            List.of(new Generation(new AssistantMessage("hello"))),
            ChatResponseMetadata.builder().usage(new DefaultUsage(10, 4, 14)).build());
    when(qwen.call(any(Prompt.class))).thenReturn(response);
    ProviderService service = new ProviderService(Map.of("qwen", qwen), auditRecorder);
    MDC.put("traceId", "trace-success");

    try {
      service.chat("s-1", profileUsing("qwen"), new Prompt("hi"));
    } finally {
      MDC.clear();
    }

    ArgumentCaptor<LlmCallAuditEntry> captor = ArgumentCaptor.forClass(LlmCallAuditEntry.class);
    verify(auditRecorder, times(1)).record(captor.capture());
    LlmCallAuditEntry entry = captor.getValue();
    assertTrue(entry.success());
    assertEquals(10, entry.promptTokens());
    assertEquals(4, entry.completionTokens());
    assertEquals(14, entry.totalTokens());
    assertEquals("trace-success", entry.traceId());
    assertNull(entry.errorMessage());
  }

  @Test
  @SuppressWarnings("checkstyle:MethodName")
  void 调用失败_审计必须留下success为false的记录() {
    ChatModel qwen = mock(ChatModel.class);
    LlmCallAuditRecorder auditRecorder = mock(LlmCallAuditRecorder.class);
    RuntimeException failure =
        new RuntimeException(
            "Authorization: Bearer secret-value api_key=private response body: confidential");
    when(qwen.call(any(Prompt.class))).thenThrow(failure);
    ProviderService service = new ProviderService(Map.of("qwen", qwen), auditRecorder);
    MDC.put("traceId", "trace-failure");

    RuntimeException actual;
    try {
      actual =
          assertThrows(
              RuntimeException.class,
              () -> service.chat("s-1", profileUsing("qwen"), new Prompt("hi")));
    } finally {
      MDC.clear();
    }

    assertSame(failure, actual);
    ArgumentCaptor<LlmCallAuditEntry> captor = ArgumentCaptor.forClass(LlmCallAuditEntry.class);
    verify(auditRecorder, times(1)).record(captor.capture());
    LlmCallAuditEntry entry = captor.getValue();
    assertFalse(entry.success());
    assertEquals("trace-failure", entry.traceId());
    assertTrue(entry.errorMessage().contains("[REDACTED]"));
    assertFalse(entry.errorMessage().contains("secret-value"));
    assertFalse(entry.errorMessage().contains("private"));
    assertFalse(entry.errorMessage().contains("confidential"));
  }

  @Test
  void unavailableUsageRemainsNull() {
    ChatModel qwen = mock(ChatModel.class);
    LlmCallAuditRecorder auditRecorder = mock(LlmCallAuditRecorder.class);
    ChatResponse noUsageResponse = mock(ChatResponse.class);
    ChatResponseMetadata noUsageMetadata = mock(ChatResponseMetadata.class);
    when(noUsageResponse.getMetadata()).thenReturn(noUsageMetadata);
    when(qwen.call(any(Prompt.class))).thenReturn(noUsageResponse);
    ProviderService service = new ProviderService(Map.of("qwen", qwen), auditRecorder);

    service.chat("s-1", profileUsing("qwen"), new Prompt("hi"));

    ArgumentCaptor<LlmCallAuditEntry> captor = ArgumentCaptor.forClass(LlmCallAuditEntry.class);
    verify(auditRecorder).record(captor.capture());
    assertNull(captor.getValue().promptTokens());
    assertNull(captor.getValue().completionTokens());
    assertNull(captor.getValue().totalTokens());
  }

  @Test
  void auditWriteFailureIsSurfacedWithoutASecondAuditAttempt() {
    ChatModel qwen = mock(ChatModel.class);
    LlmCallAuditRecorder auditRecorder = mock(LlmCallAuditRecorder.class);
    RuntimeException auditFailure = new RuntimeException("database unavailable");
    when(qwen.call(any(Prompt.class))).thenReturn(response("hello"));
    doThrow(auditFailure).when(auditRecorder).record(any(LlmCallAuditEntry.class));
    ProviderService service = new ProviderService(Map.of("qwen", qwen), auditRecorder);

    RuntimeException actual =
        assertThrows(
            RuntimeException.class,
            () -> service.chat("s-1", profileUsing("qwen"), new Prompt("hi")));

    assertSame(auditFailure, actual);
    verify(qwen, times(1)).call(any(Prompt.class));
    verify(auditRecorder, times(1)).record(any(LlmCallAuditEntry.class));
  }

  private static Profile profileUsing(String providerName) {
    return new Profile(
        "agent",
        "",
        new Profile.Identity("Agent", "prompt"),
        new Profile.ProviderSelection(providerName, "model-1", 0.7),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        new Profile.Settings(10, 20));
  }

  private static ChatResponse response(String text) {
    return new ChatResponse(List.of(new Generation(new AssistantMessage(text))));
  }
}
