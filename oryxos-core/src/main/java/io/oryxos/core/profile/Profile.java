package io.oryxos.core.profile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Immutable runtime configuration for one Agent. */
public record Profile(
    String name,
    String description,
    Identity identity,
    ProviderSelection provider,
    List<String> tools,
    List<String> mcpServers,
    List<Map<String, String>> channels,
    List<Map<String, String>> schedules,
    List<String> bootstrap,
    Settings settings) {

  public Profile {
    name = requireText(name, "name");
    description = Objects.requireNonNull(description, "description must not be null");
    identity = Objects.requireNonNull(identity, "identity must not be null");
    provider = Objects.requireNonNull(provider, "provider must not be null");
    tools = immutableStrings(tools, "tools");
    mcpServers = immutableStrings(mcpServers, "mcpServers");
    channels = immutableMaps(channels, "channels", List.of("name"));
    schedules = immutableMaps(schedules, "schedules", List.of("cron", "zone", "message"));
    bootstrap = immutableStrings(bootstrap, "bootstrap");
    settings = Objects.requireNonNull(settings, "settings must not be null");
  }

  @Override
  public List<String> tools() {
    return defensiveList(tools);
  }

  @Override
  public List<String> mcpServers() {
    return defensiveList(mcpServers);
  }

  @Override
  public List<Map<String, String>> channels() {
    return defensiveMaps(channels);
  }

  @Override
  public List<Map<String, String>> schedules() {
    return defensiveMaps(schedules);
  }

  @Override
  public List<String> bootstrap() {
    return defensiveList(bootstrap);
  }

  public record Identity(String agentName, String prompt) {

    public Identity {
      agentName = requireText(agentName, "agentName");
      prompt = requireText(prompt, "prompt");
    }
  }

  public record ProviderSelection(String name, String model, double temperature) {

    public ProviderSelection {
      name = requireText(name, "provider.name");
      model = requireText(model, "provider.model");
      if (!Double.isFinite(temperature) || temperature < 0.0 || temperature > 2.0) {
        throw new IllegalArgumentException("provider.temperature must be between 0.0 and 2.0");
      }
    }
  }

  public record Settings(int maxIterations, int maxHistoryTurns) {

    public Settings {
      if (maxIterations <= 0) {
        throw new IllegalArgumentException("maxIterations must be positive");
      }
      if (maxHistoryTurns <= 0) {
        throw new IllegalArgumentException("maxHistoryTurns must be positive");
      }
    }
  }

  private static String requireText(String value, String fieldName) {
    Objects.requireNonNull(value, fieldName + " must not be null");
    if (value.isBlank()) {
      throw new IllegalArgumentException(fieldName + " must not be blank");
    }
    return value;
  }

  private static <T> List<T> defensiveList(List<T> values) {
    return Collections.unmodifiableList(new ArrayList<>(values));
  }

  private static List<Map<String, String>> defensiveMaps(List<Map<String, String>> values) {
    List<Map<String, String>> copy = new ArrayList<>();
    for (Map<String, String> value : values) {
      copy.add(Collections.unmodifiableMap(new LinkedHashMap<>(value)));
    }
    return Collections.unmodifiableList(copy);
  }

  private static List<String> immutableStrings(List<String> values, String fieldName) {
    if (values == null) {
      return List.of();
    }
    for (String value : values) {
      requireText(value, fieldName + " entry");
    }
    return List.copyOf(values);
  }

  private static List<Map<String, String>> immutableMaps(
      List<Map<String, String>> values, String fieldName, List<String> requiredKeys) {
    if (values == null) {
      return List.of();
    }
    return values.stream().map(value -> immutableMap(value, fieldName, requiredKeys)).toList();
  }

  private static Map<String, String> immutableMap(
      Map<String, String> value, String fieldName, List<String> requiredKeys) {
    Objects.requireNonNull(value, fieldName + " entry must not be null");
    Map<String, String> copy = new LinkedHashMap<>(value);
    for (String key : requiredKeys) {
      requireText(copy.get(key), fieldName + "." + key);
    }
    return Map.copyOf(copy);
  }
}
