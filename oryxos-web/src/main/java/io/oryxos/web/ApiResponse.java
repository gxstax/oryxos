package io.oryxos.web;

import java.time.Instant;

/** Standard successful API response envelope. */
public record ApiResponse<T>(String code, String message, T data, Instant timestamp) {

  /** Creates a successful response with the current timestamp. */
  public static <T> ApiResponse<T> success(T data) {
    return new ApiResponse<>("SUCCESS", "Success", data, Instant.now());
  }
}
