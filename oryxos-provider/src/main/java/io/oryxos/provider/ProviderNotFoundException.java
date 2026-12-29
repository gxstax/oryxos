package io.oryxos.provider;

/** Raised before an external call when a Profile names an unavailable provider. */
public final class ProviderNotFoundException extends RuntimeException {

  public ProviderNotFoundException(String providerName) {
    super("Provider not found: " + providerName);
  }
}
