package io.oryxos.web.trace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class TraceIdFilterTest {

  private final TraceIdFilter filter = new TraceIdFilter();

  @AfterEach
  void clearMdc() {
    MDC.clear();
  }

  @Test
  void generatesTraceIdWhenHeaderIsMissing() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    MockHttpServletResponse response = new MockHttpServletResponse();

    filter.doFilter(
        request,
        response,
        (servletRequest, servletResponse) ->
            assertEquals(
                response.getHeader(TraceContext.HEADER_NAME), MDC.get(TraceContext.MDC_KEY)));

    String traceId = response.getHeader(TraceContext.HEADER_NAME);
    assertTrue(traceId.matches("[a-f0-9]{32}"));
    assertNull(MDC.get(TraceContext.MDC_KEY));
  }

  @Test
  void propagatesValidTraceId() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    MockHttpServletResponse response = new MockHttpServletResponse();
    request.addHeader(TraceContext.HEADER_NAME, "client-trace_123");

    filter.doFilter(request, response, (servletRequest, servletResponse) -> {});

    assertEquals("client-trace_123", response.getHeader(TraceContext.HEADER_NAME));
    assertNull(MDC.get(TraceContext.MDC_KEY));
  }

  @Test
  void replacesInvalidTraceIdAndRestoresPreviousMdcValue() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    MockHttpServletResponse response = new MockHttpServletResponse();
    request.addHeader(TraceContext.HEADER_NAME, "invalid trace id");
    MDC.put(TraceContext.MDC_KEY, "previous-trace");

    filter.doFilter(request, response, (servletRequest, servletResponse) -> {});

    String traceId = response.getHeader(TraceContext.HEADER_NAME);
    assertTrue(traceId.matches("[a-f0-9]{32}"));
    assertEquals("previous-trace", MDC.get(TraceContext.MDC_KEY));
  }
}
