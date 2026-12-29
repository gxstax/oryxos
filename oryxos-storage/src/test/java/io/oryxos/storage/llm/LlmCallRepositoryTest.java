package io.oryxos.storage.llm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.oryxos.core.provider.LlmCallAuditEntry;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(LlmCallAuditRecorderAdapter.class)
class LlmCallRepositoryTest {

  private static final Path DATABASE_PATH = createDatabasePath();

  @Autowired private LlmCallRepository repository;

  @Autowired private LlmCallAuditRecorderAdapter recorder;

  @Autowired private DataSource dataSource;

  @DynamicPropertySource
  static void databaseProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + DATABASE_PATH);
    registry.add("spring.datasource.driver-class-name", () -> "org.sqlite.JDBC");
    registry.add(
        "spring.jpa.database-platform", () -> "org.hibernate.community.dialect.SQLiteDialect");
    registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
    registry.add("spring.flyway.locations", () -> "classpath:db/migration/sqlite");
  }

  @Test
  void productionMigrationCreatesAuditableColumnsAndRepositoryPersistsRows() {
    LlmCallAuditEntry entry =
        new LlmCallAuditEntry(
            "session-1",
            "qwen",
            "qwen-plus",
            10,
            4,
            14,
            true,
            null,
            "trace-1",
            23,
            Instant.parse("2026-12-28T00:00:00Z"));

    recorder.record(entry);

    LlmCall stored = repository.findAll().getFirst();
    assertEquals("session-1", stored.getSessionId());
    assertEquals("qwen", stored.getProvider());
    assertEquals("qwen-plus", stored.getModel());
    assertEquals(10, stored.getPromptTokens());
    assertEquals(4, stored.getCompletionTokens());
    assertEquals(14, stored.getTotalTokens());
    assertTrue(stored.isSuccess());
    assertNull(stored.getErrorMessage());
    assertEquals("trace-1", stored.getTraceId());
    assertEquals(23, stored.getDurationMs());
    assertEquals(entry.createdAt(), stored.getCreatedAt());

    JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
    Set<String> columns =
        new HashSet<>(
            jdbcTemplate.query(
                "SELECT name FROM pragma_table_info('llm_calls')",
                (resultSet, rowNumber) -> resultSet.getString("name")));
    assertTrue(columns.contains("success"));
    assertTrue(columns.contains("error_message"));
  }

  @SpringBootConfiguration
  @EnableAutoConfiguration
  @EntityScan(basePackageClasses = LlmCall.class)
  @EnableJpaRepositories(basePackageClasses = LlmCallRepository.class)
  static class TestApplication {}

  private static Path createDatabasePath() {
    try {
      Path path = Files.createTempFile("oryxos-llm-calls-", ".db");
      path.toFile().deleteOnExit();
      return path;
    } catch (IOException exception) {
      throw new ExceptionInInitializerError(exception);
    }
  }
}
