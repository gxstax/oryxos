package io.oryxos.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Converts framework-level failures into stable API error envelopes. */
@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  /** Handles malformed payloads and validation failures. */
  @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
  public ResponseEntity<ErrorResponse> handleBadRequest(Exception exception) {
    LOGGER.debug("Rejected invalid request", exception);
    return response(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Invalid request");
  }

  /** Handles requests for resources that do not exist. */
  @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
  public ResponseEntity<ErrorResponse> handleNotFound(Exception exception) {
    LOGGER.debug("Requested resource was not found", exception);
    return response(HttpStatus.NOT_FOUND, "NOT_FOUND", "Resource not found");
  }

  /** Handles explicit HTTP status failures, including service unavailability. */
  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<ErrorResponse> handleResponseStatus(ResponseStatusException exception) {
    HttpStatusCode status = exception.getStatusCode();
    String message = exception.getReason();
    if (message == null || message.isBlank()) {
      message = "Request failed";
    }
    return response(status, errorCode(status), message);
  }

  /** Handles unexpected failures without exposing internal details. */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleUnexpected(Exception exception) {
    LOGGER.error("Unhandled API exception", exception);
    return response(
        HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", "An unexpected error occurred");
  }

  private ResponseEntity<ErrorResponse> response(
      HttpStatusCode status, String errorCode, String message) {
    return ResponseEntity.status(status).body(ErrorResponse.of(errorCode, message));
  }

  private String errorCode(HttpStatusCode status) {
    return switch (status.value()) {
      case 400 -> "BAD_REQUEST";
      case 404 -> "NOT_FOUND";
      case 503 -> "SERVICE_UNAVAILABLE";
      default -> "HTTP_" + status.value();
    };
  }
}
