package io.oryxos.storage.llm;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("database-integration")
class PostgreSqlMigrationIT {

  @Test
  void postgresqlMigrationCreatesEquivalentAuditColumns() throws SQLException {
    String url = requiredEnvironment("ORYXOS_POSTGRES_TEST_URL");
    String username = requiredEnvironment("ORYXOS_POSTGRES_TEST_USERNAME");
    String password = requiredEnvironment("ORYXOS_POSTGRES_TEST_PASSWORD");
    Flyway flyway =
        Flyway.configure()
            .dataSource(url, username, password)
            .locations("classpath:db/migration/postgresql")
            .cleanDisabled(false)
            .load();

    flyway.clean();
    flyway.migrate();

    Set<String> columns = new HashSet<>();
    try (var connection = DriverManager.getConnection(url, username, password);
        var resultSet = connection.getMetaData().getColumns(null, null, "llm_calls", null)) {
      while (resultSet.next()) {
        columns.add(resultSet.getString("COLUMN_NAME"));
      }
    }
    assertTrue(
        columns.containsAll(
            Set.of(
                "id",
                "session_id",
                "provider",
                "model",
                "prompt_tokens",
                "completion_tokens",
                "total_tokens",
                "success",
                "error_message",
                "trace_id",
                "duration_ms",
                "created_at")));
  }

  private static String requiredEnvironment(String name) {
    String value = System.getenv(name);
    if (value == null || value.isBlank()) {
      throw new IllegalStateException(name + " must be set for database integration tests");
    }
    return value;
  }
}
