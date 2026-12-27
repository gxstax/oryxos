package io.oryxos.web.error;

import java.util.Objects;

/** Base exception for failures that have an explicit public API representation. */
public final class OryxException extends RuntimeException {

  private final ErrorCode errorCode;

  public OryxException(ErrorCode errorCode, String message) {
    super(message);
    this.errorCode = Objects.requireNonNull(errorCode, "errorCode");
  }

  public ErrorCode getErrorCode() {
    return errorCode;
  }
}
