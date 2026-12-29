package io.oryxos.provider.config;

import java.net.URI;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Global provider connection settings. */
@ConfigurationProperties(prefix = "oryxos")
public record ProviderProperties(List<ProviderConnection> providers) {

  public ProviderProperties {
    providers = providers == null ? List.of() : List.copyOf(providers);
  }

  public record ProviderConnection(String name, String type, String apiKey, URI baseUrl) {}
}
