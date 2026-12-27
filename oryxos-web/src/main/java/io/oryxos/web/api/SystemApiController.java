package io.oryxos.web.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Minimal system endpoints that verify the shared HTTP execution path. */
@RestController
@RequestMapping(ApiPaths.V1)
@Tag(name = "System", description = "OryxOS system status and metadata")
public final class SystemApiController {

  private final String applicationName;
  private final String applicationVersion;

  public SystemApiController(
      @Value("${spring.application.name:oryxos}") String applicationName,
      @Value("${info.application.version:unknown}") String applicationVersion) {
    this.applicationName = applicationName;
    this.applicationVersion = applicationVersion;
  }

  @GetMapping(value = "/health", produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(operationId = "getSystemHealth", summary = "Get the public application status")
  public SystemHealthResponse health() {
    return new SystemHealthResponse("UP");
  }

  @GetMapping(value = "/info", produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(operationId = "getSystemInfo", summary = "Get public application metadata")
  public SystemInfoResponse info() {
    return new SystemInfoResponse(applicationName, applicationVersion, Runtime.version().feature());
  }
}
