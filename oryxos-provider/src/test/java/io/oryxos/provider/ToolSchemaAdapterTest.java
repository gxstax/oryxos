package io.oryxos.provider;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.oryxos.core.tool.JsonSchema;
import io.oryxos.core.tool.OryxTool;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;

class ToolSchemaAdapterTest {

  @Test
  void preservesNestedSchemaFieldsWithoutAnExecutionPath() {
    String schema =
        """
        {"type":"object","properties":{"query":{"type":"string"},"filters":{"type":"array","items":{"type":"object","properties":{},"required":[]}}},"required":["query"]}
        """
            .trim();
    OryxTool tool = mock(OryxTool.class);
    when(tool.getName()).thenReturn("search");
    when(tool.getDescription()).thenReturn("Search documents");
    when(tool.getInputSchema()).thenReturn(new JsonSchema(schema));
    ToolSchemaAdapter adapter = new ToolSchemaAdapter();

    List<ToolCallback> callbacks = adapter.adapt(List.of(tool));

    assertEquals(1, callbacks.size());
    ToolCallback callback = callbacks.getFirst();
    assertEquals("search", callback.getToolDefinition().name());
    assertEquals("Search documents", callback.getToolDefinition().description());
    assertEquals(schema, callback.getToolDefinition().inputSchema());

    clearInvocations(tool);
    assertThrows(UnsupportedOperationException.class, () -> callback.call("{}"));
    verifyNoInteractions(tool);
  }
}
