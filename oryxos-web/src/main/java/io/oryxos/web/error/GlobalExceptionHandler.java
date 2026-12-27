package io.oryxos.web.error;

import io.oryxos.web.trace.TraceContext;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Converts HTTP failures into RFC 9457 Problem Details without exposing internals. */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

  private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);
  private static final String TYPE_PREFIX = "urn:oryxos:problem:";

  @ExceptionHandler(OryxException.class)
  ResponseEntity<ProblemDetail> handleOryxException(
      OryxException exception, HttpServletRequest request) {
    ErrorCode errorCode = exception.getErrorCode();
    ProblemDetail problem = createProblem(errorCode, exception.getMessage(), request);
    return ResponseEntity.status(errorCode.status()).body(problem);
  }

  @ExceptionHandler(Exception.class)
  ResponseEntity<ProblemDetail> handleUnexpectedException(
      Exception exception, HttpServletRequest request) {
    LOGGER.error("Unhandled HTTP request failure", exception);
    ErrorCode errorCode = ErrorCode.INTERNAL_ERROR;
    ProblemDetail problem = createProblem(errorCode, "An unexpected error occurred", request);
    return ResponseEntity.status(errorCode.status()).body(problem);
  }

  @Override
  protected ResponseEntity<Object> handleExceptionInternal(
      Exception exception,
      Object body,
      HttpHeaders headers,
      HttpStatusCode statusCode,
      WebRequest request) {
    ErrorCode errorCode = ErrorCode.fromStatus(statusCode.value());
    ProblemDetail problem =
        body instanceof ProblemDetail existing
            ? existing
            : ProblemDetail.forStatusAndDetail(statusCode, errorCode.title());
    decorate(problem, errorCode, requestUri(request));
    return new ResponseEntity<>(problem, headers, statusCode);
  }

  private static ProblemDetail createProblem(
      ErrorCode errorCode, String detail, HttpServletRequest request) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(errorCode.status(), detail);
    decorate(problem, errorCode, request.getRequestURI());
    return problem;
  }

  private static void decorate(ProblemDetail problem, ErrorCode errorCode, String requestUri) {
    problem.setTitle(errorCode.title());
    problem.setType(URI.create(TYPE_PREFIX + kebabCase(errorCode)));
    if (requestUri != null && !requestUri.isBlank()) {
      problem.setInstance(URI.create(requestUri));
    }
    problem.setProperty("errorCode", errorCode.name());
    String traceId = MDC.get(TraceContext.MDC_KEY);
    if (traceId != null) {
      problem.setProperty("traceId", traceId);
    }
  }

  private static String requestUri(WebRequest request) {
    if (request instanceof ServletWebRequest servletWebRequest) {
      return servletWebRequest.getRequest().getRequestURI();
    }
    return null;
  }

  private static String kebabCase(ErrorCode errorCode) {
    return errorCode.name().toLowerCase(Locale.ROOT).replace('_', '-');
  }
}
