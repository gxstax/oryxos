package io.oryxos.web.api;

import io.swagger.v3.oas.annotations.media.Schema;

/** Public application metadata. */
@Schema(name = "SystemInfo")
public record SystemInfoResponse(
    @Schema(description = "Application name", example = "oryxos") String name,
    @Schema(description = "Application version", example = "0.1.0-SNAPSHOT") String version,
    @Schema(description = "Java feature version", example = "21") int javaVersion) {}
