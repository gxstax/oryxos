package io.oryxos.web.openapi;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** OpenAPI metadata shared by all OryxOS HTTP APIs. */
@Configuration(proxyBeanMethods = false)
public class OpenApiConfiguration {

  @Bean
  OpenAPI oryxOsOpenApi(@Value("${info.application.version:unknown}") String applicationVersion) {
    return new OpenAPI()
        .info(
            new Info()
                .title("OryxOS API")
                .version(applicationVersion)
                .description("Enterprise Agent Harness OS API"));
  }
}
