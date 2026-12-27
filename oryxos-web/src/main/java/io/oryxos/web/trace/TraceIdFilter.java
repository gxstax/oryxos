package io.oryxos.web.trace;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Adds a bounded trace identifier to each HTTP request, response, and log record. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public final class TraceIdFilter extends OncePerRequestFilter {

  private static final Pattern VALID_TRACE_ID = Pattern.compile("[A-Za-z0-9._-]{1,64}");

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String previousTraceId = MDC.get(TraceContext.MDC_KEY);
    String traceId = resolveTraceId(request.getHeader(TraceContext.HEADER_NAME));
    MDC.put(TraceContext.MDC_KEY, traceId);
    response.setHeader(TraceContext.HEADER_NAME, traceId);

    try {
      filterChain.doFilter(request, response);
    } finally {
      restorePreviousTraceId(previousTraceId);
    }
  }

  private static String resolveTraceId(String candidate) {
    if (candidate != null && VALID_TRACE_ID.matcher(candidate).matches()) {
      return candidate;
    }
    return UUID.randomUUID().toString().replace("-", "");
  }

  private static void restorePreviousTraceId(String previousTraceId) {
    if (previousTraceId == null) {
      MDC.remove(TraceContext.MDC_KEY);
    } else {
      MDC.put(TraceContext.MDC_KEY, previousTraceId);
    }
  }
}
