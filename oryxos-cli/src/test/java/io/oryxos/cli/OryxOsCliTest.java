package io.oryxos.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.PrintWriter;
import java.io.StringWriter;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

class OryxOsCliTest {

  @Test
  void printsVersion() {
    StringWriter output = new StringWriter();
    CommandLine commandLine = new CommandLine(new OryxOsCli());
    commandLine.setOut(new PrintWriter(output));

    int exitCode = commandLine.execute("--version");

    assertEquals(0, exitCode);
    assertTrue(output.toString().contains("OryxOS 0.1.0-SNAPSHOT"));
  }

  @Test
  void printsVersionWhenNoArgumentsAreProvided() {
    StringWriter output = new StringWriter();
    CommandLine commandLine = new CommandLine(new OryxOsCli());
    commandLine.setOut(new PrintWriter(output));

    int exitCode = commandLine.execute();

    assertEquals(0, exitCode);
    assertTrue(output.toString().contains("OryxOS 0.1.0-SNAPSHOT"));
  }
}
