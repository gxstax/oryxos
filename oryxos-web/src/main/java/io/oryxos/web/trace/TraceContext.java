package io.oryxos.web.trace;

/** Shared HTTP trace identifiers and MDC access. */
public final class TraceContext {

  public static final String HEADER_NAME = "X-Trace-Id";
  public static final String MDC_KEY = "traceId";

  private TraceContext() {}
}
