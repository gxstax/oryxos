package io.oryxos.core.profile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class ProfileTest {

  @Test
  void allFieldsRemainImmutableAndFaithful() {
    Map<String, String> channel = new LinkedHashMap<>(Map.of("name", "cli"));
    Map<String, String> schedule =
        new LinkedHashMap<>(
            Map.of("cron", "0 0 8 * * *", "zone", "Asia/Shanghai", "message", "daily"));

    Profile profile =
        new Profile(
            "ops-agent",
            "Operations assistant",
            new Profile.Identity("Oryx", "Help with operations"),
            new Profile.ProviderSelection("qwen", "qwen-plus", 0.7),
            List.of("http_get"),
            List.of("github-mcp"),
            List.of(channel),
            List.of(schedule),
            List.of("AGENTS.md"),
            new Profile.Settings(10, 20));

    channel.put("name", "changed");
    schedule.put("message", "changed");

    assertEquals("ops-agent", profile.name());
    assertEquals("qwen", profile.provider().name());
    assertEquals("qwen-plus", profile.provider().model());
    assertEquals(0.7, profile.provider().temperature());
    assertEquals("cli", profile.channels().getFirst().get("name"));
    assertEquals("daily", profile.schedules().getFirst().get("message"));
    assertThrows(
        UnsupportedOperationException.class,
        () -> profile.channels().getFirst().put("name", "forbidden"));
    assertThrows(UnsupportedOperationException.class, () -> profile.tools().add("shell"));
  }

  @Test
  void collectionsDefaultToEmptyAndProviderValuesAreValidated() {
    Profile profile =
        new Profile(
            "minimal",
            "",
            new Profile.Identity("Agent", "Act helpfully"),
            new Profile.ProviderSelection("qwen", "qwen-plus", 0.0),
            null,
            null,
            null,
            null,
            null,
            new Profile.Settings(1, 1));

    assertEquals(List.of(), profile.tools());
    assertEquals(List.of(), profile.mcpServers());
    assertEquals(List.of(), profile.channels());
    assertEquals(List.of(), profile.schedules());
    assertEquals(List.of(), profile.bootstrap());
    assertThrows(
        IllegalArgumentException.class, () -> new Profile.ProviderSelection(" ", "qwen-plus", 0.7));
    assertThrows(
        IllegalArgumentException.class, () -> new Profile.ProviderSelection("qwen", " ", 0.7));
    assertThrows(
        IllegalArgumentException.class,
        () -> new Profile.ProviderSelection("qwen", "qwen-plus", 2.1));
  }

  @Test
  void profileDoesNotContainSkillOrNotificationChannelFields() {
    Set<String> fieldNames =
        Arrays.stream(Profile.class.getRecordComponents())
            .map(RecordComponent::getName)
            .collect(Collectors.toSet());

    assertFalse(fieldNames.contains("skills"));
    assertFalse(fieldNames.contains("notifyChannels"));
  }

  @Test
  void registryReturnsExactProfileAndRejectsDuplicateNames() {
    Profile first = profile("first", "qwen");
    Profile second = profile("second", "deepseek");
    ProfileRegistry registry = new ProfileRegistry(List.of(first, second));

    assertEquals(second, registry.get("second"));
    assertThrows(
        IllegalArgumentException.class,
        () -> new ProfileRegistry(List.of(first, profile("first", "kimi"))));
    assertThrows(IllegalArgumentException.class, () -> registry.get("missing"));
  }

  private static Profile profile(String name, String providerName) {
    return new Profile(
        name,
        "",
        new Profile.Identity(name, "prompt"),
        new Profile.ProviderSelection(providerName, "model", 0.7),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        new Profile.Settings(10, 20));
  }
}
