package io.oryxos.core.tool;

/** Tool metadata exposed to model-provider schema adapters. */
public interface OryxTool {

  String getName();

  String getDescription();

  JsonSchema getInputSchema();
}
