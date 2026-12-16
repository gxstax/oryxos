package io.oryxos.web;

import java.time.Instant;

/** Standard API error response envelope. */
public record ErrorResponse(String errorCode, String message, Instant timestamp) {

  /** Creates an error response with the current timestamp. */
  public static ErrorResponse of(String errorCode, String message) {
    return new ErrorResponse(errorCode, message, Instant.now());
  }
}
