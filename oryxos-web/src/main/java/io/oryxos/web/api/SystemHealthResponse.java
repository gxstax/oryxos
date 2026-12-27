package io.oryxos.web.api;

import io.swagger.v3.oas.annotations.media.Schema;

/** Minimal application health response for API clients. */
@Schema(name = "SystemHealth")
public record SystemHealthResponse(
    @Schema(description = "Application status", example = "UP") String status) {}
