package io.oryxos.boot.provider;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import io.oryxos.boot.OryxOsApplication;
import io.oryxos.core.profile.Profile;
import io.oryxos.provider.ProviderService;
import io.oryxos.storage.llm.LlmCallRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@Tag("integration")
@SpringBootTest(classes = OryxOsApplication.class)
@DirtiesContext
class ProviderSmokeIT {

  private static final Path DATABASE_PATH = createDatabasePath();

  @Autowired private ProviderService providerService;

  @Autowired private LlmCallRepository repository;

  @DynamicPropertySource
  static void properties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + DATABASE_PATH);
    registry.add("spring.datasource.driver-class-name", () -> "org.sqlite.JDBC");
    registry.add(
        "spring.jpa.database-platform", () -> "org.hibernate.community.dialect.SQLiteDialect");
    registry.add("spring.flyway.locations", () -> "classpath:db/migration/sqlite");
    registry.add("oryxos.providers[0].name", () -> "qwen-smoke");
    registry.add("oryxos.providers[0].type", () -> "dashscope");
    registry.add("oryxos.providers[0].api-key", () -> requiredEnvironment("DASHSCOPE_API_KEY"));
  }

  @Test
  void realProviderReturnsTextAndPersistsSuccessfulAudit() {
    long before = repository.count();
    Profile profile =
        new Profile(
            "provider-smoke",
            "Real provider smoke test",
            new Profile.Identity("Smoke", "Answer briefly"),
            new Profile.ProviderSelection(
                "qwen-smoke", environmentOrDefault("ORYXOS_SMOKE_MODEL", "qwen-plus"), 0.1),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            new Profile.Settings(1, 1));

    ChatResponse response =
        providerService.chat("provider-smoke-session", profile, new Prompt("Reply with OK."));

    assertFalse(response.getResult().getOutput().getText().isBlank());
    assertEquals(before + 1, repository.count());
    assertEquals(
        1,
        repository.findAll().stream()
            .filter(call -> "provider-smoke-session".equals(call.getSessionId()))
            .filter(call -> call.isSuccess())
            .count());
  }

  private static String requiredEnvironment(String name) {
    String value = System.getenv(name);
    if (value == null || value.isBlank()) {
      throw new IllegalStateException(name + " must be set for the real provider smoke test");
    }
    return value;
  }

  private static String environmentOrDefault(String name, String defaultValue) {
    String value = System.getenv(name);
    return value == null || value.isBlank() ? defaultValue : value;
  }

  private static Path createDatabasePath() {
    try {
      Path path = Files.createTempFile("oryxos-provider-smoke-", ".db");
      path.toFile().deleteOnExit();
      return path;
    } catch (IOException exception) {
      throw new ExceptionInInitializerError(exception);
    }
  }
}
