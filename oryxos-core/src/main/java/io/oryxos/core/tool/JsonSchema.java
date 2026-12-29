package io.oryxos.core.tool;

import java.util.Objects;

/** Immutable JSON Schema text used at the core/provider boundary. */
public record JsonSchema(String value) {

  public JsonSchema {
    Objects.requireNonNull(value, "value must not be null");
    value = value.trim();
    if (value.isEmpty() || !value.startsWith("{") || !value.endsWith("}")) {
      throw new IllegalArgumentException("value must be a JSON object");
    }
  }
}
