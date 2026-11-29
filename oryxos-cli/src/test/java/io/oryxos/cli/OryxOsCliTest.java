package io.oryxos.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

class OryxOsCliTest {

  @Test
  void printsVersionWhenRunWithoutArguments() {
    CommandResult result = execute();

    assertEquals(0, result.exitCode());
    assertTrue(result.output().startsWith("OryxOS "));
  }

  @Test
  void printsVersionForVersionOption() {
    CommandResult result = execute("--version");

    assertEquals(0, result.exitCode());
    assertTrue(result.output().startsWith("OryxOS "));
  }

  private CommandResult execute(String... args) {
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    CommandLine commandLine = new CommandLine(new OryxOsCli());
    commandLine.setOut(new PrintWriter(output, true, StandardCharsets.UTF_8));

    int exitCode = commandLine.execute(args);
    return new CommandResult(exitCode, output.toString(StandardCharsets.UTF_8).trim());
  }

  private record CommandResult(int exitCode, String output) {
  }
}
