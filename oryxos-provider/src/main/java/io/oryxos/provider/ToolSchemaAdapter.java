package io.oryxos.provider;

import io.oryxos.core.tool.OryxTool;
import java.util.List;
import java.util.Objects;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.DefaultToolDefinition;
import org.springframework.ai.tool.definition.ToolDefinition;

/** Converts Oryx Tool metadata to non-executable Spring AI schema carriers. */
public final class ToolSchemaAdapter {

  public List<ToolCallback> adapt(List<OryxTool> tools) {
    if (tools == null || tools.isEmpty()) {
      return List.of();
    }
    return tools.stream().map(this::adapt).toList();
  }

  private ToolCallback adapt(OryxTool tool) {
    Objects.requireNonNull(tool, "tool must not be null");
    ToolDefinition definition =
        new DefaultToolDefinition(
            requireText(tool.getName(), "tool name"),
            Objects.requireNonNull(tool.getDescription(), "tool description must not be null"),
            Objects.requireNonNull(tool.getInputSchema(), "tool schema must not be null").value());
    return new SchemaOnlyToolCallback(definition);
  }

  private static String requireText(String value, String fieldName) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(fieldName + " must not be blank");
    }
    return value;
  }

  private record SchemaOnlyToolCallback(ToolDefinition toolDefinition) implements ToolCallback {

    @Override
    public ToolDefinition getToolDefinition() {
      return toolDefinition;
    }

    @Override
    public String call(String toolInput) {
      throw new UnsupportedOperationException("Schema-only Tool callbacks cannot execute");
    }
  }
}
