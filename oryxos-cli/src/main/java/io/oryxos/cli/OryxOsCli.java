package io.oryxos.cli;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.IVersionProvider;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

@Command(
    name = "oryxos",
    description = "OryxOS command-line interface",
    mixinStandardHelpOptions = true,
    versionProvider = OryxOsCli.VersionProvider.class
)
public class OryxOsCli implements Runnable {

  private static final String PRODUCT_NAME = "OryxOS";
  private static final String DEVELOPMENT_VERSION = "development";
  private static final String POM_PROPERTIES =
      "/META-INF/maven/io.oryxos/oryxos-cli/pom.properties";

  @Spec
  private CommandSpec commandSpec;

  public static void main(String[] args) {
    int exitCode = new CommandLine(new OryxOsCli()).execute(args);
    System.exit(exitCode);
  }

  @Override
  public void run() {
    commandSpec.commandLine().getOut().println(versionLine());
  }

  static String versionLine() {
    String version = OryxOsCli.class.getPackage().getImplementationVersion();
    if (version == null || version.isBlank()) {
      version = readMavenVersion();
    }
    return PRODUCT_NAME + " " + version;
  }

  private static String readMavenVersion() {
    try (InputStream input = OryxOsCli.class.getResourceAsStream(POM_PROPERTIES)) {
      if (input == null) {
        return DEVELOPMENT_VERSION;
      }
      Properties properties = new Properties();
      properties.load(input);
      return properties.getProperty("version", DEVELOPMENT_VERSION);
    } catch (IOException exception) {
      return DEVELOPMENT_VERSION;
    }
  }

  public static final class VersionProvider implements IVersionProvider {

    @Override
    public String[] getVersion() {
      return new String[]{versionLine()};
    }
  }
}
