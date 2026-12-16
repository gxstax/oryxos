package io.oryxos.cli;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.IVersionProvider;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

/** Command-line entry point for OryxOS. */
@Command(
    name = "oryxos",
    description = "OryxOS command-line interface",
    mixinStandardHelpOptions = true,
    versionProvider = OryxOsCli.VersionProvider.class)
public final class OryxOsCli implements Runnable {

  private static final String PRODUCT_NAME = "OryxOS";
  private static final String FALLBACK_VERSION = "0.1.0-SNAPSHOT";

  @Spec private CommandSpec commandSpec;

  /** Runs the command-line application. */
  public static void main(String[] args) {
    int exitCode = new CommandLine(new OryxOsCli()).execute(args);
    System.exit(exitCode);
  }

  @Override
  public void run() {
    commandSpec.commandLine().getOut().println(versionText());
  }

  private static String versionText() {
    String implementationVersion = OryxOsCli.class.getPackage().getImplementationVersion();
    String version = implementationVersion == null ? FALLBACK_VERSION : implementationVersion;
    return PRODUCT_NAME + " " + version;
  }

  /** Resolves the version used by Picocli's standard version option. */
  static final class VersionProvider implements IVersionProvider {

    @Override
    public String[] getVersion() {
      return new String[] {versionText()};
    }
  }
}
