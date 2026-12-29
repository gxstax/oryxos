package io.oryxos.boot;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** OryxOS Spring Boot application. */
@SpringBootApplication(scanBasePackages = "io.oryxos")
@EntityScan(basePackages = "io.oryxos.storage")
@EnableJpaRepositories(basePackages = "io.oryxos.storage")
public class OryxOsApplication {

  private static final String DEFAULT_ORYXOS_ROOT = ".oryxos";

  /** Starts OryxOS. */
  public static void main(String[] args) {
    prepareDefaultDatabaseDirectory();
    SpringApplication.run(OryxOsApplication.class, args);
  }

  private static void prepareDefaultDatabaseDirectory() {
    String databaseUrl = System.getenv("ORYXOS_DATABASE_URL");
    if (databaseUrl != null && !databaseUrl.isBlank()) {
      return;
    }
    String configuredRoot = System.getenv("ORYXOS_ROOT");
    String root =
        configuredRoot == null || configuredRoot.isBlank() ? DEFAULT_ORYXOS_ROOT : configuredRoot;
    try {
      Files.createDirectories(Path.of(root));
    } catch (IOException exception) {
      throw new UncheckedIOException("Unable to create OryxOS workspace root: " + root, exception);
    }
  }
}
